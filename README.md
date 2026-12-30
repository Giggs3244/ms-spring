# microservice-ecommerce

# Orden de ejecución

+ config-server
+ discovery-server
+ api gateway
+ microservices...

# Actualizar configuración en tiempo real

- Realizar el cambio en el repositorio privado: https://github.com/Giggs3244/ms-ecommerce-config-data
- Invocar el endpoint /refresh del microservicio impactado por el cambio de configuración. Invocar el endpoint completo de la instancia. No invocar el api gateway (localhost:9000).

# Permitir la ejecución de multiples instancias del mismo microservicio

![allow-multiple-instances.png](allow-multiple-instances.png)

# Habilitar VM Options en cada microservicio y asignar un instance-id aleatorio

Esto para que el Servidor Descubrimiento de Eureka, identifique a todas las instancias de un microservicio particular de forma diferente a cada una y no asuma que multiples instancias son la misma porque comparten el mismo id.

- Colocar -Deureka.instance.instance-id=${spring.application.name}:${random.uuid} en la caja de VM options

![allow-vm-options.png](allow-vm-options.png)

# Para ejecutar y probar las peticiones Http (unicamente en la version ultimate de intellij)

+ Abrir el archivo generated-requests.http en IntelliJ IDEA
+ Ejecutar la petición deseada
+ En el archivo scratches/http-client.env.json, se encuentra la configuración de OAuth2 (así se referencia la configuración del archivo: Authorization: Bearer {{$auth.token("keycloak")}})

### Contenido del archivo

```application/json
  {
  "dev": {
  "Security": {
  "Auth": {
  "keycloak": {
  "Type": "OAuth2",
  "Grant Type": "Password",
  "Token URL": "http://localhost:8080/realms/ecommerce-realm/protocol/openid-connect/token",
  "Client ID": "api-gatewat-client",
  "Client Secret": "iFhqFCdTNd8nZtV16mgBlkBgo4Ycoq1a7bYmsQUu3Ht8jykWiwDHit3DZc5sMTMRd8eMYekvsGPrJb85SMJQXC",
  "Username": "test_user",
  "Password": "123"
  }
  }
  }
  }
  }
```

# Keycloak

## Para ingresar como admin

http://localhost:8080/

## Para ingresar a Keycloak como un usuario


http://localhost:8080/realms/ecommerce-realm/account

# Actuator

## Revisar estado circuit breaker con actuator

http://localhost:port_ms/actuator/circuitbreakers

# RabbitMQ

## Para ingresar a la consola web de RabbitMQ

+ http://localhost:15672/
+ user: guest
+ pass: guest
+ Configuracion definida en el archivo docker-compose.yml

# Discovery server (Spring Eureka)

+ http://localhost:8761/
+ Definicion en el archivo: D:\repositories\java\microservice-ecommerce\discovery-server\src\main\resources\application.yaml

# Config server 

+ Se accede a traves del puerto 8888, seguido del nombre del archivo que se quiere revisar, se utiliza: default (por defecto) cuando no se tienen perfiles configurados (no tengo idea como se configuran)
+ http://localhost:8888/api-gateway/default
+ http://localhost:8888/notification-service-prod/default