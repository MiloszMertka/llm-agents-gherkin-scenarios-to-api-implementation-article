Feature: checkout process
  As a customer
  I want to complete my purchase
  So that I can receive my products

  Scenario: Successful checkout
    Given the basket contains the following products:
    """
      [
        {
          "id": 1,
          "name": "Wireless Mouse",
          "price": 29.99,
          "quantity": 1
        },
        {
          "id": 2,
          "name": "Wireless Keyboard",
          "price": 49.99,
          "quantity": 1
        }
      ]
    """
    And I have provided the following shipping details:
    """
      {
        "name": "John Doe",
        "address": "123 Main St, Anytown, USA",
        "phone": "555-1234"
      }
    """
    When I proceed to checkout with the following payment details:
    """
      {
        "cardNumber": "4111111111111111",
        "expiryDate": "12/25",
        "cvv": "123"
      }
    """
    Then the checkout should be completed successfully
    And I should receive an order confirmation

  Scenario: Checkout with an empty basket
    Given the basket is empty
    When I attempt to proceed to checkout
    Then I should see an error message indicating the basket is empty

  Scenario: Invalid payment details during checkout
    Given the basket contains the following products:
    """
      [
        {
          "id": 3,
          "name": "USB-C Charger",
          "price": 19.99,
          "quantity": 1
        }
      ]
    """
    And I have provided the following shipping details:
    """
      {
        "name": "Jane Smith",
        "address": "456 Oak St, Othertown, USA",
        "phone": "555-5678"
      }
    """
    When I proceed to checkout with the following payment details:
    """
      {
        "cardNumber": "1234567890123456",
        "expiryDate": "01/20",
        "cvv": "000"
      }
    """
    Then I should see an error message indicating invalid payment details

  Scenario: Insufficient stock during checkout
    Given the basket contains the following products:
    """
      [
        {
          "id": 4,
          "name": "Laptop Stand",
          "price": 39.99,
          "quantity": 3
        }
      ]
    """
    And the product with id 4 has only 2 units in stock
    And I have provided the following shipping details:
    """
      {
        "name": "Alice Johnson",
        "address": "789 Pine St, Sometown, USA",
        "phone": "555-9012"
      }
    """
    When I proceed to checkout with the following payment details:
    """
      {
        "cardNumber": "4111111111111111",
        "expiryDate": "11/24",
        "cvv": "456"
      }
    """
    Then I should see an error message indicating insufficient stock for the product with id 4