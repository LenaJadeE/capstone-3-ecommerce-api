package org.yearup.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.models.User;
import org.yearup.service.ProductService;
import org.yearup.service.ShoppingCartService;
import org.yearup.service.UserService;

import java.security.Principal;

@RestController
@RequestMapping("cart")
@CrossOrigin
@PreAuthorize("isAuthenticated()")
public class ShoppingCartController
{

    private final ShoppingCartService shoppingCartService;
    private final UserService userService;
    private final ProductService productService;

    public ShoppingCartController(ShoppingCartService shoppingCartService, UserService userService, ProductService productService)
    {
        this.shoppingCartService = shoppingCartService;
        this.userService = userService;
        this.productService = productService;
    }

    @GetMapping("")
    public ShoppingCart getCart(Principal principal)
    {
        int userId = getUserId(principal);
        return shoppingCartService.getByUserId(userId);
    }

    @PostMapping("products/{productId}")
    public ResponseEntity<ShoppingCart> addProduct(@PathVariable int productId, Principal principal)
    {
        int userId = getUserId(principal);

        if (productService.getById(productId) == null)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);

        ShoppingCart cart = shoppingCartService.addProduct(userId, productId);
        return ResponseEntity.status(HttpStatus.CREATED).body(cart);
    }

    @PutMapping("products/{productId}")
    public ShoppingCart updateProduct(@PathVariable int productId, @RequestBody ShoppingCartItem item, Principal principal)
    {
        int userId = getUserId(principal);
        return shoppingCartService.updateQuantity(userId, productId, item.getQuantity());
    }

    @DeleteMapping("")
    public ShoppingCart clearCart(Principal principal)
    {
        int userId = getUserId(principal);
        return shoppingCartService.clearCart(userId);
    }

    private int getUserId(Principal principal)
    {
        User user = userService.getByUserName(principal.getName());

        if (user == null)
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);

        return user.getId();
    }
}
