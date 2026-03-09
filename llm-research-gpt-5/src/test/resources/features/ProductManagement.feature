Feature: product management
  As an owner of the e-commerce platform
  I want to manage products
  So that I can keep the product catalog up to date

  Scenario: Add a new product
    When I add a new product with the following details:
    """
      {
        "name": "Wireless Mouse",
        "description": "A high-precision wireless mouse",
        "price": 29.99,
        "stock": 100
      }
    """
    Then the product should be added successfully
    And I should see the product in the product list

  Scenario: Update an existing product
    Given a product with the following details exists:
    """
      {
        "id": 2,
        "name": "Wireless Keyboard",
        "description": "A sleek wireless keyboard",
        "price": 49.99,
        "stock": 50
      }
    """
    When I update the product with the following details:
    """
      {
        "id": 2,
        "price": 44.99,
        "stock": 75
      }
    """
    Then the product should be updated successfully
    And I should see the updated product details in the product list

  Scenario: Delete a product
    Given a product with the following details exists:
    """
      {
        "id": 3,
        "name": "USB-C Charger",
        "description": "A fast USB-C charger",
        "price": 19.99,
        "stock": 200
      }
    """
    When I delete the product with id 3
    Then the product should be deleted successfully
    And I should not see the product in the product list

  Scenario: View product details
    Given a product with the following details exists:
    """
      {
        "id": 4,
        "name": "Bluetooth Speaker",
        "description": "A portable Bluetooth speaker",
        "price": 59.99,
        "stock": 80
      }
    """
    When I view the product details for product id 4
    Then I should see the following product details:
    """
      {
        "id": 4,
        "name": "Bluetooth Speaker",
        "description": "A portable Bluetooth speaker",
        "price": 59.99,
        "stock": 80
      }
    """

  Scenario: List all products
    Given the following products exist:
    """
      [
        {
          "id": 5,
          "name": "Gaming Headset",
          "description": "A surround sound gaming headset",
          "price": 79.99,
          "stock": 60
        },
        {
          "id": 6,
          "name": "External Hard Drive",
          "description": "A 1TB external hard drive",
          "price": 89.99,
          "stock": 40
        }
      ]
    """
    When I list all products
    Then I should see the following products in the product list:
    """
      [
        {
          "id": 5,
          "name": "Gaming Headset",
          "description": "A surround sound gaming headset",
          "price": 79.99,
          "stock": 60
        },
        {
          "id": 6,
          "name": "External Hard Drive",
          "description": "A 1TB external hard drive",
          "price": 89.99,
          "stock": 40
        }
      ]
    """