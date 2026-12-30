# Microservicio Inventory

### get all
#### usando api gateway localhost:9000 usando el microservicio directo localhost:8082
GET http://localhost:9000/api/v1/inventory

### create
POST http://localhost:8082/api/v1/inventory
Content-Type: application/json

{
  "sku": "iPhone 14 Pro Max",
  "quantity": 1000
}

### refresh config
POST http://localhost:8082/actuator/refresh

### check quantity
GET http://localhost:8082/api/v1/inventory/iPhone 15 Pro Max?
    quantity={{$random.integer(2000)}}

# Microservicio Order

### check error: empty
#### usando api gateway localhost:9000 usando el microservicio directo localhost:8081
POST http://localhost:9000/api/v1/order
Content-Type: application/json

{
  "orderLineItemsDtoList": []
}

### refresh config
POST http://localhost:62851/actuator/refresh

### create order
POST http://localhost:9000/api/v1/order
Authorization: Bearer {{$auth.token("keycloak")}}
Content-Type: application/json

{
  "email": "bryan@gmail.com",
  "orderLineItemsDtoList": [{
    "sku": "iPhone 14 Pro Max",
    "price": 1500.50,
    "quantity": 3
  }]
}

### check error: invalid body
#### para comprobar la respuesta personalizada
POST http://localhost:9000/api/v1/order
Content-Type: application/json

{
  "orderLineItemsDtoList": [{
    "sku": "",
    "price": -1500.50,
    "quantity": 0
  },
    {
      "sku": "iphone_18_pro_max",
      "price": 1200,
      "quantity": -3
    }]
}

### check error: invalid quantity
POST http://localhost:8081/api/v1/order
Content-Type: application/json

{
  "orderLineItemsDtoList": [{
    "sku": "",
    "price": -1500.50,
    "quantity": 0
  },
    {
      "sku": "iphone_18_pro_max",
      "price": 1200,
      "quantity": -3
    }]
}

### get all
GET http://localhost:9000/api/v1/order
Authorization: Bearer {{$auth.token("keycloak")}}

### get specific order
GET http://localhost:8081/api/v1/order/1

# Microservicio Product
### get all
#### usando api gateway localhost:9000 usando el microservicio directo localhost:8080
GET http://localhost:9000/api/v1/products
Authorization: Bearer {{$auth.token("keycloak")}}

### get specific product
GET http://localhost:9000/api/v1/products/4
Authorization: Bearer {{$auth.token("keycloak")}}

### health check
GET http://localhost:9000/actuator/health

### create product
POST http://localhost:9000/api/v1/products
Authorization: Bearer {{$auth.token("keycloak-admin")}}
Content-Type: application/json

{
    "name": "Monitor Samsung Odyssey G5",
    "description": "34 pulgadas",
    "price": 700000
}

### refresh config
POST http://localhost:8080/actuator/refresh
