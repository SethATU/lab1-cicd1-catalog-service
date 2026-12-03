#CICD-1 / Lab1 / Catalog Service

<--Architecture Diagram-->

Browser / Swagger
+ --> Catalog Service: Port 8081 
  + --> GET/products
  + --> GET/products/{id}
  + --> GET/products/min-price
  + --> GET/products/by-category
  + --> POST/products
+ --> Order Service: Port 8082



<--End-->

<--Lab Work-->

- Lab1 / Service Boundaries
- Lab2 / Jpa H2
- Lab3 / Openfeign Config
- Lab4 / SQL Fiddle: https://dbfiddle.uk/EMhjl-8E
- Lab5 / JPQL and JPA Relationships

<--End-->

## Docker Reflection - Lab 7
**1. Why must Maven package run before docker build?**  
The Dockerfile doesn't compile anything it only copies an already built JAR from target/ into the image. If mvn package hasn't run there's no JAR to copy and the build fails

**2. What is the difference between an image and a running container?**  
An image is a read only reusable package containing the Java runtime and the application JAR A container is a running instance created from an image

**3. What does 8082:8082 mean? Does EXPOSE 8082 alone make the app accessible from the host?**  
8082:8082 means host port:container port it forwards traffic arriving on port 8082 of my pc to port 8082 inside the container EXPOSE 8082 only documents which port the app listens on

**4. Why might a Feign request to localhost:8081 fail when Order runs in its own container?**  
Each container has its own network namespace so localhost inside the Order container means the Order container itself not my pc or the Catalog container Nothing is listening on port 8081 there so the request fails

**5. Why did the Catalog Product survive docker compose down and up -d? What would happen with an in-memory H2 database?**  
H2 was configured to write its database file to /app/data which is mounted from the named volume catalog_data docker compose down removes the container and network but not named volumes so the new container mounted the same volume and found the existing data  

[Catalog and Order Docker images]
<img width="1903" height="531" alt="image" src="https://github.com/user-attachments/assets/bdff7026-9c64-4d25-8d58-51b6dd5b14ed" />
