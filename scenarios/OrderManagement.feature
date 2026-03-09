Feature: order management
  As an owner of the e-commerce platform
  I want to manage customer orders
  So that I can ensure appropriate order processing and delivery

  Scenario: View all orders
    Given the following orders exist:
    """
      [
        {
          "id": 101,
          "customer": {
            "name": "John Smith",
            "address": "456 Oak St, Othertown, USA",
            "phone": "555-5678"
          },
          "status": "Processing"
        },
        {
          "id": 102,
          "customer": {
              "name": "Jane Doe",
              "address": "123 Main St, Anytown, USA",
              "phone": "555-1234"
          },
          "status": "Shipped"
        }
      ]
    """
    When I view all orders
    Then I should see a list of all orders with their details

  Scenario: View order details
    Given an order with the following details exists:
    """
      {
        "id": 101,
        "status": "Processing",
        "customer": {
          "name": "Alice Johnson",
          "address": "789 Pine St, Sometown, USA",
          "phone": "555-9012"
        },
        "items": [
          {
            "id": 1,
            "name": "Wireless Mouse",
            "quantity": 2,
            "price": 29.99
          },
          {
            "id": 2,
            "name": "Wireless Keyboard",
            "quantity": 1,
            "price": 49.99
          }
        ]
      }
    """
    When I view the details of the order with id 101
    Then I should see the complete details of the order including items, quantities, and prices

  Scenario: Ship an order
    Given an order with the following details exists:
    """
      {
        "id": 103,
        "customer": {
          "name": "Bob Williams",
          "address": "321 Maple St, Newtown, USA",
          "phone": "555-3456"
        },
        "status": "Processing"
      }
    """
    When I ship the order with id 103
    Then the order should be marked as shipped successfully
    And I should see the order status as "Shipped" when I view the order details

  Scenario: Cannot ship an already shipped order
    Given an order with the following details exists:
    """
      {
        "id": 105,
        "customer": {
          "name": "Eve Thompson",
          "address": "987 Birch St, Oldtown, USA",
          "phone": "555-6543"
        },
        "status": "Shipped"
      }
    """
    When I attempt to ship the order with id 105
    Then I should see an error message indicating the order has already been shipped

  Scenario: Cannot cancel a shipped order
    Given an order with the following details exists:
    """
      {
        "id": 106,
        "customer": {
          "name": "Frank Miller",
          "address": "321 Spruce St, Newtown, USA",
          "phone": "555-4321"
        },
        "status": "Shipped"
      }
    """
    When I attempt to cancel the order with id 106
    Then I should see an error message indicating the order cannot be cancelled as it has already been shipped

  Scenario: Cancel an order
    Given an order with the following details exists:
    """
      {
        "id": 104,
        "customer": {
          "name": "Carol Davis",
          "address": "654 Cedar St, Oldtown, USA",
          "phone": "555-7890"
        },
        "status": "Processing"
      }
    """
    When I cancel the order with id 104
    Then the order should be cancelled successfully
    And I should see the order status as "Cancelled" when I view the order details

  Scenario: Cannot ship a cancelled order
    Given an order with the following details exists:
    """
      {
        "id": 107,
        "customer": {
          "name": "Grace Lee",
          "address": "159 Walnut St, Smalltown, USA",
          "phone": "555-9876"
        },
        "status": "Cancelled"
      }
    """
    When I attempt to ship the order with id 107
    Then I should see an error message indicating the order has been cancelled and cannot be shipped