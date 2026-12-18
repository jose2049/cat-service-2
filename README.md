http://localhost:8080/swagger-ui/index.html#/product-controller/getByCategory
[
  {
    "id": 0,
    "name": "string",
    "price": 0,
    "category": {
      "id": 0,
      "name": "string",
      "price": 0
    }
  }
]
http://localhost:8080/swagger-ui/index.html#/product-controller/create
{
  "name": "string",
  "price": 0,
  "category_id": 0
}

The way to run tests is by using mockito. It allows to mock an object to test the behaviour of a method
1 @MockBean is deprecated in Spring Boot 3.2+ and replaced by Spring Framework’s @MockitoBean, which offers faster, 
more efficient, and more isolated mocking.

2 Because there's one database for product and one database for category

3 HTTP 200 only confirms that the request was successful. It doesn't confirm that the endpoint returned the correct 
products

4 Because a product should not be saved if its category doesn't exist

5 Not necessarily. Because mockito supplies the expected result without executing the actual database query. In order to
test the JPQL query it would be needed a repository integration test to load the JPA components and tests the repository
methods against a test database