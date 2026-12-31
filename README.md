# Video Game Store E-Commerce API

A Spring Boot REST API for an online video game store. Shoppers can browse and search console games, PC games and gaming accessories, keep a shopping cart, update their profile and check out, and admins can add, change and delete product categories. I was the backend developer: I built the categories, cart, profile and checkout APIs and fixed two bugs in the product API that the live website was already using.

## Features

- Browse all categories: Console Games, PC Games and Gaming Accessories
- See one category, or every product in a category
- Admins can add, change and delete categories (a user gets 403, and no token gets 401)
- Search products by category, minimum price, maximum price and subcategory, alone or together
- Admins can update a product, including its stock
- Register and log in with a JWT token
- A shopping cart saved in the database: add a product, change its quantity, or clear the cart
- See and update your own profile: name, email, phone and shipping address
- Check out: the cart becomes an order with one line item per product, shipped to your profile's address

## How to run it

1. Clone the repository: `git clone https://github.com/LenaJadeE/capstone-3-ecommerce-api.git`
2. In MySQL Workbench, open `database/create_database_videogamestore.sql` and run the whole script.
3. Open the project in IntelliJ (Java 17, Maven set to Bundled).
4. In the run configuration for `ECommerceApplication`, add the environment variables `DB_NAME=videogamestore` and `DB_PASSWORD` (your MySQL password).
5. Run `ECommerceApplication`. The console shows the Video Game Store banner, and the API starts at `http://localhost:8080`.
6. Open `capstone-client-videogamestore/index.html` in Chrome to use the website, or import `insomnia-collection.yaml` into Insomnia and run **0 - Setup** first.

## Screenshots
![architecture.png](screenshots/architecture.png)
![webpage.png](screenshots/webpage.png)
![webpage2.png](screenshots/webpage2.png)
![webpage3.png](screenshots/webpage3.png)
![webpage4.png](screenshots/webpage4.png)
![webpage5.png](screenshots/webpage5.png)
## Interesting code

The product search was leaving products out. The website asked for every console game, but only some came back. When I stepped through `ProductService.search()` with the debugger, every filter was correct except the last one: `.filter(Product::isFeatured)` threw away every product that wasn't featured, even when the shopper never asked for featured products. Removing that one line fixed it, and now each filter only applies when the shopper sends it:

```java
public List<Product> search(Integer categoryId, BigDecimal minPrice, BigDecimal maxPrice, String subCategory)
{
    List<Product> products = categoryId != null
            ? productRepository.findByCategoryId(categoryId)
            : productRepository.findAll();

    return products.stream()
                   .filter(p -> minPrice == null || p.getPrice().compareTo(minPrice) >= 0)
                   .filter(p -> maxPrice == null || p.getPrice().compareTo(maxPrice) <= 0)
                   .filter(p -> subCategory == null || subCategory.equalsIgnoreCase(p.getSubCategory()))
                   .toList();
}
```

The second bug was in `ProductService.update()`: it copied every field onto the saved product except `stock`, so the API answered 200 but the stock never changed in the database. Adding `existing.setStock(product.getStock());` fixed it.

## Future Versions

Ranked by priority:

1. **Order history:** users see their past orders and what was in each one, with a new `GET /orders` endpoint and a `findByUserId` query in `OrderRepository`.
2. **Stock checks at checkout:** refuse an order when there isn't enough stock, and lower the stock when an order is placed.
3. **Product reviews and ratings:** shoppers rate the games they bought.
4. **Discount codes:** a code at checkout that lowers the price of each line item.
5. **Wish list:** works like the cart, saved per user, without checkout.