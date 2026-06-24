# README

# Summary  
Uses Jackson streaming parser to load the file. The file is never loaded into memory.
Parses only the relevant fields; cca3 and borders.
Builds an in memory map of cca3.
It is loaded only once during spring-boot start.
All these points are done to be efficient.
This is an unweighted graph problem. So we are solving the route by BFS algorithm.


# Country Routing Service  
### **Shortest Land Route Between Countries Using Their `cca3` Codes**

This Spring Boot application exposes a single REST endpoint that computes the **shortest land‑border route** between two countries.  
It uses the official dataset from:

```
https://raw.githubusercontent.com/mledoze/countries/master/countries.json
```

The dataset is loaded **efficiently** at startup using **Jackson Streaming**, and the routing is computed using an in‑memory graph with a **Breadth‑First Search (BFS)** algorithm.

---

## Features

- **Single REST endpoint**: `/routing/{origin}/{destination}`
- **Efficient JSON parsing** using Jackson Streaming (`JsonParser`)
- **Graph‑based BFS routing** for shortest land path
- **Fast in‑memory lookup** after initial load
- **Meaningful error handling** (400 when no land route exists)
- **Zero heavy deserialization** — only `cca3` and `borders` fields are parsed

---

# REST Endpoint

## **GET `/routing/{origin}/{destination}`**

### **Path Parameters**
| Parameter | Description |
|----------|-------------|
| **origin** | Starting country (`cca3` code) |
| **destination** | Target country (`cca3` code) |

---

## Example Request

```
GET /routing/CZE/ITA
```

---

## Example Successful Response

```json
{
  "route": ["CZE", "AUT", "ITA"]
}
```

This means:

- Czech Republic → Austria → Italy  
- All transitions are **land borders**

---

## Example Error Response (No Land Route)

```json
{
  "error": "No land route found"
}
```

Returned with **HTTP 400**.

---

# How the Service Works

## **Efficient Data Loading (Jackson Streaming)**  
During application startup (`@PostConstruct`):

- The file `countries.json` is read from `src/main/resources`
- Jackson Streaming (`JsonParser`) iterates through the array
- Only two fields are extracted:
  - `cca3`
  - `borders`
- A graph is built:

```
Map<String, List<String>> adjacencyList
```

This avoids loading hundreds of unnecessary fields and keeps memory usage minimal.

---

## **In‑Memory Graph Structure**

Each country is a node.  
Each border is an edge.

Example:

```
CZE → [AUT, DEU, POL, SVK]
AUT → [CZE, ITA, DEU, CHE, HUN, SVN, LIE]
```

---

## **Shortest Path Search (BFS)**

The service uses **Breadth‑First Search**, which guarantees:

- The shortest number of border crossings  
- Optimal performance for unweighted graphs  
- Very fast execution (typically milliseconds)

---

# Performance Characteristics

### **Startup Time**
- O(N) to parse the JSON file  
- N ≈ number of countries (~250)

### **Memory Usage**
- O(N + E) for adjacency list  
- E ≈ number of borders

### **Route Lookup**
- BFS: **O(N + E)** worst case  
- Typically resolves in **milliseconds**

### **Why BFS?**
- Graph is small  
- Edges are unweighted  
- BFS is optimal and extremely fast

---

# Running the Application

## **1. Clone the repository**
```
cd <your-project>
```

## **2. Build the project**
```
mvn clean install
```

## **3. Run the Spring Boot application**
```
mvn spring-boot:run
```

## **4. Test the endpoint**
```
curl http://localhost:8080/routing/CZE/ITA
```

---

# Project Structure (Relevant Parts)

```
src/main/resources/countries.json
src/main/java/.../RoutingController.java
src/main/java/.../CountryGraphService.java
```

---

# Summary

This service provides:

- A **single, clean REST endpoint**
- **Efficient** JSON parsing using Jackson Streaming
- **Fast** in‑memory BFS routing
- **Accurate** land‑border paths between countries
- **Clear** error handling

It’s lightweight, scalable, and ideal for interview tasks, coding challenges, or real‑world microservices.

