package com.ufund.api.ufundapi.controller;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.*;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import com.ufund.api.ufundapi.model.ShoppingCart;
import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.persistence.ShoppingCartDAO;
import com.ufund.api.ufundapi.persistence.NeedDAO;



@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("cart")
public class ShoppingCartController {
    private static final Logger LOG = Logger.getLogger(NeedController.class.getName());
    private ShoppingCartDAO ShoppingCartDAO;
	private NeedDAO needDao; 

    public ShoppingCartController(ShoppingCartDAO ShoppingCartDAO, NeedDAO needDao) {
        this.ShoppingCartDAO = ShoppingCartDAO;
		this.needDao = needDao; 
    }


    @GetMapping("/{username}")
	public ResponseEntity<ShoppingCart> getShoppingCart(@PathVariable("username") String usernameString) {
		LOG.info("GET /cart/" + usernameString);
		try {
			ShoppingCart cart = ShoppingCartDAO.getShoppingCart(usernameString);
			return new ResponseEntity<ShoppingCart>(cart, HttpStatus.OK);
		} catch (IOException e) {
			LOG.log(Level.SEVERE, e.getLocalizedMessage());
			return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

    @PostMapping("/{username}/add/need")
	public ResponseEntity<ShoppingCart> addItemToCart(@PathVariable("username") String usernameString, @RequestBody Need need) {
		LOG.info("POST /cart/" + usernameString +"/add/need");
		try {
			Need globalNeed = needDao.getNeed(need.getName());
			if(globalNeed != null){
				need.setCost(globalNeed.getCost());
				need.setRequiredQuantity(globalNeed.getRequiredQuantity());
				need.setType(globalNeed.getType());
				ShoppingCart cart = ShoppingCartDAO.addItemToShoppingCart(usernameString, need);
				return new ResponseEntity<ShoppingCart>(cart, HttpStatus.OK);
			}else{
				return new ResponseEntity<>(HttpStatus.NOT_FOUND);
			}
		} catch (IOException e) {
			LOG.log(Level.SEVERE, e.getLocalizedMessage());
			return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

    @PostMapping("/{username}/delete/need")
	public ResponseEntity<ShoppingCart> deleteItemToCart(@PathVariable("username") String usernameString, @RequestBody Need need) {
		LOG.info("POST /cart/" + usernameString +"/delete/need");
		try {
			ShoppingCart cart = ShoppingCartDAO.deleteItemFromShoppingCart(usernameString, need);
			return new ResponseEntity<ShoppingCart>(cart, HttpStatus.OK);
		} catch (IOException e) {
			LOG.log(Level.SEVERE, e.getLocalizedMessage());
			return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PostMapping("/{username}/checkout")
	public ResponseEntity<ShoppingCart> checkout(@PathVariable("username") String usernameString) {
		LOG.info("POST /cart/" + usernameString + "/checkout");
		try {
			ShoppingCart cart = ShoppingCartDAO.getShoppingCart(usernameString);
			for(Need need : cart.getItemsInShoppingCart()){
				int cartNeedQuantity = need.getCurrentQuantity(); 
				needDao.modifyNeedQuantity(need.getName(), cartNeedQuantity);
				ShoppingCartDAO.deleteItemFromShoppingCart(usernameString, need);
			}
			return new ResponseEntity<ShoppingCart>(cart, HttpStatus.OK);
		} catch (IOException e) {
			LOG.log(Level.SEVERE, e.getLocalizedMessage());
			return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PutMapping("/{username}/increment")
    public ResponseEntity<ShoppingCart> incrementItem(@PathVariable("username") String usernameString, @RequestBody Need need) {
        LOG.info("PUT /cart/" + usernameString + "/increment/need");
        try {
            ShoppingCart cart = ShoppingCartDAO.incrementItemInShoppingCart(usernameString, need);
            return new ResponseEntity<>(cart, HttpStatus.OK);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("/{username}/decrement")
    public ResponseEntity<ShoppingCart> decrementItem(@PathVariable("username") String usernameString, @RequestBody Need need) {
        LOG.info("PUT /cart/" + usernameString + "/decrement/need");
        try {
            ShoppingCart cart = ShoppingCartDAO.decrementItemInShoppingCart(usernameString, need);
            return new ResponseEntity<>(cart, HttpStatus.OK);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, e.getLocalizedMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

}
