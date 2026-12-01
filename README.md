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