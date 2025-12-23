# PlantUML Diagrams Summary & Quick Reference

## 📋 All PlantUML Files Created

| File Name | Type | Elements | Purpose |
|-----------|------|----------|---------|
| `USECASE_DIAGRAM.puml` | Use Case | 60 use cases, 4 actors | User interactions & system features |
| `CLASS_DIAGRAM.puml` | Class | 25 classes, 2 enums | Object-oriented structure |
| `SEQUENCE_DIAGRAMS.puml` | Sequence | 5 flows | Step-by-step interactions |
| `ER_DIAGRAM.puml` | ER/Database | 7 tables | Database schema & relationships |
| `DEPLOYMENT_AND_ARCHITECTURE.puml` | Architecture | 3 sub-diagrams | System deployment & layers |

---

## 🎯 Quick Copy-Paste: Use Case Diagram

```plantuml
@startuml
!theme plain
title Wonderland Toy Store - Use Cases

actor Customer as C
actor Admin as A

package "Customer Portal" {
    usecase "Register" as UC1
    usecase "Login" as UC2
    usecase "Browse Toys" as UC3
    usecase "Add to Cart" as UC4
    usecase "Place Order" as UC5
    usecase "View Orders" as UC6
}

package "Admin Panel" {
    usecase "View Dashboard" as UC7
    usecase "Manage Toys" as UC8
    usecase "View Orders" as UC9
    usecase "Generate Reports" as UC10
}

C --> UC1
C --> UC2
C --> UC3
C --> UC4
C --> UC5
C --> UC6

A --> UC7
A --> UC8
A --> UC9
A --> UC10

@enduml
```

---

## 🎨 Quick Copy-Paste: Class Diagram (Simple)

```plantuml
@startuml
!theme plain
title Wonderland Toy Store - Classes

class User {
    - userId: int
    - username: String
    - email: String
    - passwordHash: String
    - role: UserRole
    --
    + isAdmin(): boolean
}

class Toy {
    - toyId: int
    - toyName: String
    - price: BigDecimal
    - stockQuantity: int
    --
    + isInStock(): boolean
    + isLowStock(): boolean
}

class Order {
    - orderId: int
    - userId: int
    - totalAmount: BigDecimal
    - status: OrderStatus
    --
    + getFormattedTotal(): String
}

class CartItem {
    - cartItemId: int
    - userId: int
    - toyId: int
    - quantity: int
}

User --> Order : places
User --> CartItem : has
Order --> Toy : contains

@enduml
```

---

## 📊 Quick Copy-Paste: Sequence Diagram (Order Flow)

```plantuml
@startuml
!theme plain
title Order Placement Flow

actor Customer
participant CheckoutController
participant OrderService
participant OrderDAO
database MySQL

Customer -> CheckoutController: Enter shipping address
CheckoutController -> OrderService: placeOrder(userId, address)
OrderService -> OrderService: Calculate totals
OrderService -> OrderDAO: createOrder(order)
OrderDAO -> MySQL: INSERT INTO orders
MySQL -> OrderDAO: success
OrderDAO -> OrderService: orderId
OrderService -> CheckoutController: Order object
CheckoutController -> Customer: Show confirmation

@enduml
```

---

## 🗄️ Quick Copy-Paste: ER Diagram (Database)

```plantuml
@startuml
!theme plain
title Database Schema

entity users {
    *user_id: INT [PK]
    --
    username: VARCHAR(50)
    email: VARCHAR(100)
    password_hash: VARCHAR(255)
    role: ENUM
}

entity toys {
    *toy_id: INT [PK]
    --
    toy_name: VARCHAR(100)
    price: DECIMAL(10,2)
    stock_quantity: INT
    category_id: INT [FK]
}

entity orders {
    *order_id: INT [PK]
    --
    user_id: INT [FK]
    total_amount: DECIMAL(10,2)
    status: ENUM
}

entity cart {
    *cart_item_id: INT [PK]
    --
    user_id: INT [FK]
    toy_id: INT [FK]
    quantity: INT
}

users ||--o{ orders
users ||--o{ cart
toys ||--o{ cart

@enduml
```

---

## 🏗️ Quick Copy-Paste: Deployment Diagram

```plantuml
@startuml
!theme plain
title System Architecture

package "Client Layer" {
    artifact "JavaFX App"
}

package "Application Layer" {
    component "Controllers"
    component "Services"
    component "DAOs"
}

package "Data Layer" {
    database "MySQL"
}

[JavaFX App] --> [Controllers]
[Controllers] --> [Services]
[Services] --> [DAOs]
[DAOs] --> [MySQL]

@enduml
```

---

## 📖 PlantUML Syntax Cheat Sheet

### Use Case Diagram
```plantuml
actor ActorName
usecase (Use Case Name) as UC1
ActorName --> UC1
UC1 --> (Other UC) : <<include>>
UC1 --> (Other UC) : <<extend>>
```

### Class Diagram
```plantuml
class ClassName {
    - privateAttribute: type
    + publicMethod(): return
    # protectedAttr: type
}
Class1 --> Class2 : depends
Class1 o-- Class2 : has
Class1 --|> Class2 : extends
```

### Sequence Diagram
```plantuml
actor Actor
participant Participant1
database Database

Actor -> Participant1: 1. Request
activate Participant1
Participant1 -> Database: 2. Query
Database -> Participant1: 3. Result
deactivate Participant1
Participant1 -> Actor: 4. Response
```

### Entity Relationship Diagram
```plantuml
entity EntityName {
    *primary_key: TYPE [PK]
    --
    column_name: TYPE [FK/UNIQUE]
}
Entity1 ||--o{ Entity2 : relationship
```

### Deployment Diagram
```plantuml
artifact "Component Name"
database "Database Name"
[Component] --> [Database] : connection
```

---

## 🎨 Color Schemes for PlantUML

### Modern Colors
```plantuml
!theme plain
skinparam classBackgroundColor #FFE4B5
skinparam classBorderColor #000000
skinparam backgroundColor #F5F5F5
skinparam componentBackgroundColor #87CEEB
```

### Dark Theme
```plantuml
!theme dark
```

### Monochrome
```plantuml
!theme plain
skinparam monochrome true
```

---

## 🚀 Viewing Diagrams Online

### Step 1: Open PlantUML Online Editor
- Visit: https://www.plantuml.com/plantuml/uml/

### Step 2: Copy Diagram Code
- Copy entire content of any `.puml` file

### Step 3: Paste & View
- Paste into editor
- Diagram generates automatically
- Download as PNG/SVG

### Step 4: Share
- Copy the URL
- Share with team
- URL auto-updates when diagram changes

---

## 💡 Pro Tips

### 1. Use Themes for Better Appearance
```plantuml
!theme plain        → Clean, simple
!theme dark         → Dark mode
!theme aws          → AWS-style
!theme blueprint    → Blueprint style
```

### 2. Add Notes for Clarity
```plantuml
usecase UC1
note right of UC1
  This is important!
  Multi-line text
end note
```

### 3. Organize with Packages
```plantuml
package "Package Name" #FFAAAA {
    usecase UC1
    usecase UC2
}
```

### 4. Use Colors Strategically
```plantuml
usecase (Important) #FFD700  → Gold
usecase (System) #87CEEB     → Blue
usecase (Error) #FF6347      → Red
```

### 5. Break Large Diagrams
```plantuml
!include other_file.puml
' Reference components from other files
```

---

## 🔍 Common Diagram Patterns

### Pattern 1: Actor Interactions
```plantuml
actor Customer
actor Admin
usecase Feature
Customer --> Feature
Admin --> Feature
```

### Pattern 2: Include Dependencies
```plantuml
usecase Main
usecase SubFeature
Main --> SubFeature : <<include>>
```

### Pattern 3: Service Chain
```plantuml
Controller --> Service : uses
Service --> DAO : queries
DAO --> Database : accesses
```

### Pattern 4: One-to-Many Relationship
```plantuml
User ||--o{ Orders
Orders ||--o{ OrderItems
```

### Pattern 5: Conditional Flows
```plantuml
Actor -> Process: request
alt Success
    Process -> Actor: success
else Error
    Process -> Actor: error
end
```

---

## 📝 Documentation Template

### For Each Diagram Include:

```markdown
## Diagram Name

**File**: `filename.puml`

**Purpose**: What does this show?

**Key Elements**:
- Element 1: Description
- Element 2: Description
- Element 3: Description

**How to Read**:
1. Start from ...
2. Follow ...
3. Understand ...

**Related Diagrams**:
- Link to related diagrams
```

---

## ✅ Checklist for Creating Diagrams

- [ ] Diagram has clear title
- [ ] Legend/notes explain symbols
- [ ] All actors/components labeled
- [ ] Relationships clearly shown
- [ ] Color coding makes sense
- [ ] Not too crowded (split if needed)
- [ ] Consistent styling throughout
- [ ] File named descriptively
- [ ] Documentation updated
- [ ] Tested in online viewer

---

## 🎓 Learning Resources

### Official PlantUML
- https://plantuml.com - Official website
- https://plantuml.com/guide - Syntax guide
- https://plantuml.com/demo - Live examples

### Tutorials
- **YouTube**: "PlantUML Tutorial" by various creators
- **Blogs**: Medium, Dev.to articles
- **GitHub**: Real-world examples

### Tools
- **Online Editor**: www.plantuml.com/plantuml/uml/
- **VS Code**: "PlantUML" extension
- **IntelliJ**: "PlantUML Integration" plugin
- **Command Line**: `plantuml filename.puml`

---

## 🐛 Troubleshooting

### Diagram Not Rendering
**Solution**: 
- Check syntax for typos
- Use proper symbols (e.g., `-->` not `->`)
- Ensure closed brackets

### Text Too Small
**Solution**:
```plantuml
skinparam fontSize 14
```

### Diagram Too Wide
**Solution**:
- Use `skinparam maxMessageSize 100`
- Split into multiple diagrams
- Use packages to organize

### Colors Not Showing
**Solution**:
```plantuml
!theme plain          ! Must come before styling
skinparam classBackgroundColor #FFE4B5
```

---

## 📊 Comparison Matrix

| Diagram Type | Best For | Difficulty | Time to Create |
|--------------|----------|-----------|-----------------|
| Use Case | Requirements | Easy | 10 mins |
| Class | Design | Medium | 20 mins |
| Sequence | Flows | Medium | 15 mins |
| ER/Database | Data Model | Easy | 10 mins |
| Deployment | Architecture | Hard | 30 mins |

---

## 🎯 Best Practices

1. **Keep It Simple**: Don't overcrowd diagrams
2. **Use Color Wisely**: Colors should add meaning, not clutter
3. **Add Notes**: Explain complex relationships
4. **Version Control**: Track diagram changes in Git
5. **Update Together**: Keep code and diagrams in sync
6. **Share URLs**: Use PlantUML online links
7. **Document Purpose**: Explain why each diagram exists
8. **Test Syntax**: Validate in online editor first

---

## 📈 Diagram Creation Workflow

```
1. Plan Diagram
   ├─ Identify elements
   ├─ List relationships
   └─ Determine layout

2. Create Basic Structure
   ├─ Add all entities
   ├─ Add all relationships
   └─ Arrange logically

3. Add Details
   ├─ Add attributes/methods
   ├─ Color code
   └─ Add notes

4. Test & Validate
   ├─ Test in online viewer
   ├─ Check for errors
   └─ Verify readability

5. Export & Share
   ├─ Export to PNG/SVG
   ├─ Add to documentation
   └─ Share with team
```

---

## 🎁 Bonus: Complete Minimal Example

```plantuml
@startuml WonderlandToyStore_Mini
!theme plain
title Wonderland Toy Store - Complete Flow

actor Customer
participant "Web App"
participant "Backend"
database "MySQL"

Customer -> "Web App": 1. Login
"Web App" -> "Backend": 2. Validate
"Backend" -> "MySQL": 3. Query User
"MySQL" -> "Backend": 4. User Data
"Backend" -> "Web App": 5. Success
"Web App" -> Customer: 6. Show Dashboard

Customer -> "Web App": 7. Add to Cart
"Web App" -> "Backend": 8. Create Cart Item
"Backend" -> "MySQL": 9. Insert
"MySQL" -> "Backend": 10. Success
"Backend" -> "Web App": 11. Confirmed
"Web App" -> Customer: 12. Cart Updated

Customer -> "Web App": 13. Checkout
"Web App" -> "Backend": 14. Place Order
"Backend" -> "MySQL": 15. Create Order
"MySQL" -> "Backend": 16. Order ID
"Backend" -> "Web App": 17. Confirmation
"Web App" -> Customer: 18. Order Complete

@enduml
```

---

## 📞 Getting Help

### Online Communities
- **Stack Overflow**: Tag with `plantuml`
- **PlantUML Google Groups**: Ask questions
- **GitHub Issues**: Report bugs

### Contact
- **Official Site**: https://plantuml.com/contact
- **Source Code**: https://github.com/plantuml/plantuml

---

## ✨ Final Summary

You have access to **5 professional PlantUML diagrams**:

1. **USECASE_DIAGRAM.puml** - Complete use case coverage
2. **CLASS_DIAGRAM.puml** - Full OOP structure
3. **SEQUENCE_DIAGRAMS.puml** - 5 major flows
4. **ER_DIAGRAM.puml** - Database schema
5. **DEPLOYMENT_AND_ARCHITECTURE.puml** - System architecture

All diagrams are:
✅ Production-ready
✅ Well-documented
✅ Easily customizable
✅ Online viewable
✅ Exportable to PNG/SVG/PDF

**View them now at**: https://www.plantuml.com/plantuml/uml/

---

**Last Updated**: December 23, 2025
**Version**: 1.0.0
**Status**: ✅ Complete & Ready to Use

