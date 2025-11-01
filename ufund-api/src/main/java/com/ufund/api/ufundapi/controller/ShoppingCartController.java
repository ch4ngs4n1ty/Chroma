package com.ufund.api.ufundapi.controller;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.*;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import com.ufund.api.ufundapi.model.ShoppingCart;
import com.ufund.api.ufundapi.model.Need;
import com.ufund.api.ufundapi.persistence.ShoppingCartDAO;
import com.ufund.api.ufundapi.persistence.NeedDAO;



@CrossOrigin(origins = {"http://localhost:4200","http://localhost:4000"})
@RestController
@RequestMapping("cart")

/**
 * Controller for handling ShoppingCart-related API requests
 * Provides endpoints for CRUD operations on ShoppingCart objects
 * @author kf5601
 * @author qth9368
 */
public class ShoppingCartController {
    private static final Logger LOG = Logger.getLogger(NeedController.class.getName());
    private ShoppingCartDAO ShoppingCartDAO;
	private NeedDAO needDao; 

	//constructor
    public ShoppingCartController(ShoppingCartDAO ShoppingCartDAO, NeedDAO needDao) {
        this.ShoppingCartDAO = ShoppingCartDAO;
		this.needDao = needDao; 
    }

	/**
	 * Retrieves the {@linkplain ShoppingCart ShoppingCart} for the specified username
	 * @param usernameString The username of the user whose shopping cart is to be retrieved
	 * @return ResponseEntity with the {@link ShoppingCart shopping cart} object and HTTP status of OK if found<br>
	 * ResponseEntity with HTTP status of NOT_FOUND if not found<br>
	 * ResponseEntity with HTTP status of INTERNAL_SERVER_ERROR otherwise
	 */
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

	/**
	 * Adds the specified {@linkplain Need Need} to the {@linkplain ShoppingCart ShoppingCart} for the specified username
	 * @param usernameString The username of the user whose shopping cart is to be modified
	 * @param need The {@link Need need} to add to the shopping cart
	 * @return ResponseEntity with the updated {@link ShoppingCart shopping cart} object and HTTP status of OK if added<br>
	 * ResponseEntity with HTTP status of NOT_FOUND if the need is not found<br>
	 * ResponseEntity with HTTP status of INTERNAL_SERVER_ERROR otherwise
	 */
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

	/**
	 * Deletes the specified {@linkplain Need Need} from the {@linkplain ShoppingCart ShoppingCart} for the specified username
	 * @param usernameString The username of the user whose shopping cart is to be modified
	 * @param need The {@link Need need} to delete from the shopping cart
	 * @return ResponseEntity with the updated {@link ShoppingCart shopping cart} object and HTTP status of OK if deleted<br>
	 * ResponseEntity with HTTP status of NOT_FOUND if the need is not found<br>
	 * ResponseEntity with HTTP status of INTERNAL_SERVER_ERROR otherwise
	 */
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

	/**
	 * Checks out the {@linkplain ShoppingCart ShoppingCart} for the specified username
	 * @param usernameString The username of the user whose shopping cart is to be checked out
	 * @return ResponseEntity with the {@link ShoppingCart shopping cart} object and HTTP status of OK if checked out<br>
	 * ResponseEntity with HTTP status of INTERNAL_SERVER_ERROR otherwise
	 */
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

	/**
	 * Increments the quantity of the specified {@linkplain Need Need} in the {@linkplain ShoppingCart ShoppingCart} for the specified username
	 * @param usernameString The username of the user whose shopping cart is to be modified
	 * @param need The {@link Need need} to increment in the shopping cart
	 * @return ResponseEntity with the updated {@link ShoppingCart shopping cart} object and HTTP status of OK if incremented<br>
	 * ResponseEntity with HTTP status of INTERNAL_SERVER_ERROR otherwise
	 */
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

	/**
	 * Decrements the quantity of the specified {@linkplain Need Need} in the {@linkplain ShoppingCart ShoppingCart} for the specified username
	 * @param usernameString The username of the user whose shopping cart is to be modified
	 * @param need The {@link Need need} to decrement in the shopping cart
	 * @return ResponseEntity with the updated {@link ShoppingCart shopping cart} object and HTTP status of OK if decremented<br>
	 * ResponseEntity with HTTP status of INTERNAL_SERVER_ERROR otherwise
	 */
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
