# **Smart Travel Booking Platform**

## **ITS 4243  Microservices and Cloud Computing - Assignment 02**

The Smart Travel Booking Platform is a distributed microservices-based backend system that manages end-to-end travel bookings. It consists of six independent Spring Boot microservices, each handling a specific domain: User, Flight, Hotel, Booking, Payment, and Notification.

---

# **Microservices**

| Microservice         | Port |
|----------------------|------|
| User Service         | 8080 |
| Flight Service       | 8081 |
| Hotel Service        | 8082 |
| Booking Service      | 8083 |
| Payment Service      | 8084 |
| Notification Service | 8085 |


---
# **Inter-Service Communication Rules**

1. Booking Service → User Service (WebClient)
2. Booking Service → Flight Service (Feign Client)
3. Booking Service → Hotel Service (Feign Client)
4. Booking Service → Notification Service (WebClient REST call)
5. Payment Service → Booking Service (WebClient)
---

# **Folder Structure**

```
smart-travel-platform/
│
├── user-service/
├── flight-service/
├── hotel-service/
├── booking-service/
├── payment-service/
└── notification-service/
```

# **End-to-End Booking Flow**

### **1. Create Booking**

User sends:

```json
{
  "userId": 1,
  "flightId": 200,
  "hotelId": 55,
  "travelDate": "2025-01-10"
}
```

### **2. Booking Flow Summery**

1. **Validate User** via WebClient → user-service
2. **Check Flight Availability** via Feign → flight-service
3. **Check Hotel Availability** via Feign → hotel-service
4. **Calculate total cost**
5. **Store booking with status** → **PENDING**
6. **Trigger notification with WebClient** → notification-service

### **3. Payment Flow **

User sends:

```json
{
  "bookingId": 1,
  "userId": 2,
  "amount": 1300.00
}
```
After payment → booking status updated to **CONFIRMED**

---

# **Service Responsibilities**

### **1. user-service**

* Create a user
* Get all users
* Get user by ID
* Update a user
* Delete a user
* Paged listing

### **2. flight-service**

* Create a flight
* Get all flights
* Get flight by ID
* Update a flight
* Delete a flight
* Check availability
* Reserve seats 

### **3. hotel-service**

* Create a hotel
* Get all hotels
* Get hotel by ID
* Update a hotel
* Delete hotel
* Check room availability
* Reserve rooms

### **4. booking-service**

* Validate a user
* Validate flight/hotel
* Calculate total price
* Save booking
* Confirm booking
* Update booking status

### **5. payment-service**

* Process payment
* Notify booking-service
* Save payment record

### **6. notification-service**

* Send notifications

---



