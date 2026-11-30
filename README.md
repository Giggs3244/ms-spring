# microservice-ecommerce

# Orden de ejecución

+ config-server
+ discovery-server
+ api gateway
+ microservices...

# Actualizar configuración en tiempo real

- Realizar el cambio en el repositorio: https://github.com/Giggs3244/ms-ecommerce-config-data
- Invocar el endpoint /refresh del microservicio impactado por el cambio de configuración. Invocar el endpoint completo de la instancia. No invocar el api gateway (localhost:9000).

# Permitir la ejecución de multiples instancias del mismo microservicio

![allow-multiple-instances.png](allow-multiple-instances.png)