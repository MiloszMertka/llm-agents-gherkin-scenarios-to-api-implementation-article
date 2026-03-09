Feature: basket management
  As a customer
  I want to manage my shopping basket
  So that I can purchase products easily

  Scenario: Add a product to the basket
    When I add a product with the following details to the basket:
    """
      {
        "id": 1,
        "name": "Wireless Mouse",
        "price": 29.99,
        "quantity": 1
      }
    """
    Then the product should be added to the basket successfully
    And I should see the product in the basket

  Scenario: Remove a product from the basket
    Given a product with the following details is in the basket:
    """
      {
        "id": 2,
        "name": "Wireless Keyboard",
        "price": 49.99,
        "quantity": 1
      }
    """
    When I remove the product with id 2 from the basket
    Then the product should be removed from the basket successfully
    And I should not see the product in the basket

  Scenario: Update product quantity in the basket
    Given a product with the following details is in the basket:
    """
      {
        "id": 3,
        "name": "USB-C Charger",
        "price": 19.99,
        "quantity": 1
      }
    """
    When I update the quantity of the product with id 3 to 2 in the basket
    Then the product quantity should be updated successfully

  Scenario: Desired product quantity exceeds available stock
    Given a product with the following details exists:
    """
      {
        "id": 4,
        "name": "Laptop Stand",
        "price": 39.99,
        "stock": 5
      }
    """
    When I try to add 10 units of the product with id 4 to the basket
    Then I should see an error message indicating insufficient stock

  Scenario: Clear the basket
    Given the basket contains the following products:
    """
      [
        {
          "id": 5,
          "name": "Monitor",
          "price": 199.99,
          "quantity": 1
        },
        {
          "id": 6,
          "name": "Keyboard",
          "price": 49.99,
          "quantity": 1
        }
      ]
    """
    When I clear the basket
    Then the basket should be empty

  Scenario: View basket contents
    Given the basket contains the following products:
    """
      [
        {
          "id": 7,
          "name": "Webcam",
          "price": 89.99,
          "quantity": 1
        },
        {
          "id": 8,
          "name": "Headphones",
          "price": 79.99,
          "quantity": 2
        }
      ]
    """
    When I view the basket contents
    Then I should see the following products in the basket:
    """
      [
        {
          "id": 7,
          "name": "Webcam",
          "price": 89.99,
          "quantity": 1
        },
        {
          "id": 8,
          "name": "Headphones",
          "price": 79.99,
          "quantity": 2
        }
      ]
    """

  Scenario: Calculate total price of the basket
    Given the basket contains the following products:
    """
      [
        {
          "id": 9,
          "name": "Smartphone",
          "price": 699.99,
          "quantity": 1
        },
        {
          "id": 10,
          "name": "Phone Case",
          "price": 19.99,
          "quantity": 2
        }
      ]
    """
    When I calculate the total price of the basket
    Then the total price should be 739.97