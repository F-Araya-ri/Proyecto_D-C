# Guía Visual: Relaciones y Mapeos en Hibernate

## Tabla de Contenidos
1. [Diagrama ER (Entity-Relationship)](#diagrama-er)
2. [Flujo de Datos](#flujo-de-datos)
3. [Ejemplos de Operaciones CRUD](#operaciones-crud)
4. [Mapeo Java-SQL](#mapeo-java-sql)

---

## Diagrama ER

### Estructura Completa de Entidades

```
┌─────────────────────────────────────────────────────────────┐
│                   CLIENTES (Tabla)                          │
│  id_cliente (PK) | nombre_cliente | telefono | direccion   │
└──────────────────────┬────────────────────────────────────┘
                       │ OneToMany
                       │ cascade=ALL
                       ↓
┌──────────────────────────────────┐
│     CLIENTES_SEG (Tabla JOIN)    │  ← Herencia JOINED
│  id_cliente | tipo_cliente       │
└──────────────────────────────────┘
         ↙ Subclases            ↖
        /                          \
    INDIVIDUO                   COMPANIA
    (tabla separada)            (tabla separada)


┌─────────────────────────────────────────────┐
│           ORDENES (Tabla)                   │
│  id_orden | fecha_orden | total | id_cliente│←─ ManyToOne
│           |             |       | (FK)      │
└──────────┬──────────────────────────────────┘
           │ OneToMany
           │ cascade=ALL
           │ orphanRemoval=true
           ↓
┌──────────────────────────────────────────────┐
│        ITEMS_ORDEN (Tabla)                   │
│  id_item | numero_linea | cantidad          │
│  id_orden (FK) | id_producto (FK)           │
└──────┬──────────────────┬────────────────────┘
       │ ManyToOne        │ ManyToOne
       │                  │
       ↓                  ↓
   ORDENES          PRODUCTOS (Tabla)
                    ├─ HARDWARE
                    ├─ SOFTWARE
                    └─ MANUAL
```

### Tabla de Herencia: CLIENTES

```sql
-- Tabla Principal
CREATE TABLE clientes (
    id_cliente INT AUTO_INCREMENT PRIMARY KEY,
    nombre_cliente VARCHAR(150) NOT NULL,
    telefono_cliente VARCHAR(20) NOT NULL,
    direccion VARCHAR(200) NOT NULL,
    DTYPE VARCHAR(31) NOT NULL  -- Discriminador de tipo
);

-- Tabla de Tipo JOIN (Herencia)
CREATE TABLE individuo (
    id_cliente INT PRIMARY KEY,
    FOREIGN KEY (id_cliente) REFERENCES clientes(id_cliente)
);

CREATE TABLE compania (
    id_cliente INT PRIMARY KEY,
    FOREIGN KEY (id_cliente) REFERENCES clientes(id_cliente)
);
```

---

## Flujo de Datos

### 1. Crear un Individuo → Guardar en BD

```
Java Code
   ↓
Individuo individuo = new Individuo();
individuo.setNombre("Carlos");
individuo.setTelefono("555-1234");
   ↓
ClienteService.crearIndividuo(individuo)
   ↓
ClienteDao.Guardarindividuo(individuo)
   ↓
Session session = sessionFactory.openSession()
Transaction tx = session.beginTransaction()
   ↓
session.persist(individuo)
   ↓ SQL Generado
INSERT INTO clientes (nombre_cliente, telefono_cliente, direccion, DTYPE)
VALUES ('Carlos', '555-1234', '...', 'Individuo')
   ↓
INSERT INTO individuo (id_cliente) VALUES (1)
   ↓
tx.commit()
session.close()
   ↓
✅ Guardado en Base de Datos
```

### 2. Crear una Orden con Items

```
Java Code
   ↓
Orden orden = new Orden()
orden.setCliente(cliente)  // Cliente debe existir
orden.setFechaOrden(new Date())
   ↓
ItemOrden item1 = new ItemOrden()
item1.setProducto(producto1)
item1.setCantidad(5)
item1.setOrden(orden)
   ↓
ItemOrden item2 = new ItemOrden()
item2.setProducto(producto2)
item2.setCantidad(3)
item2.setOrden(orden)
   ↓
orden.setItems([item1, item2])
   ↓
Session session = sessionFactory.openSession()
Transaction tx = session.beginTransaction()
   ↓
session.persist(orden)  // Cascade persiste items también
   ↓ SQL Generado
INSERT INTO ordenes (fecha_orden, total_orden, id_cliente)
VALUES ('2026-04-16', 1500.00, 1)  -- id_orden = 1
   ↓
INSERT INTO items_orden (numero_linea, cantidad, id_orden, id_producto)
VALUES (1, 5, 1, 10)
VALUES (2, 3, 1, 20)
   ↓
tx.commit()
session.close()
   ↓
✅ Orden y Items guardados
```

### 3. Leer un Cliente y sus Órdenes

```
Java Code
   ↓
ClienteDao.BuscarporId(1)
   ↓
try(Session session = sessionFactory.openSession())
   ↓
Cliente cliente = session.get(Cliente.class, 1)
   ↓ SQL Generado
SELECT * FROM clientes WHERE id_cliente = 1
   ↓ Resultado
Cliente[id=1, nombre="Juan", ordenes=2 órdenes]
   └─ Orden[id=1, fecha=2026-04-01]
      ├─ ItemOrden[id=1, cantidad=5, producto=Hardware]
      └─ ItemOrden[id=2, cantidad=3, producto=Software]
   └─ Orden[id=2, fecha=2026-04-10]
      └─ ItemOrden[id=3, cantidad=1, producto=Manual]
   ↓
session.close()
   ↓
✅ Cliente y relaciones cargadas
```

---

## Operaciones CRUD

### CREATE (Crear)

```java
// ✅ Opción 1: Guardar un individuo
Session session = sessionFactory.openSession();
Transaction tx = session.beginTransaction();

Individuo cliente = new Individuo();
cliente.setNombre("Ana");
cliente.setTelefono("555-9999");
cliente.setDireccion("Calle Principal 123");

session.persist(cliente);
tx.commit();
session.close();


// ✅ Opción 2: Guardar con try-with-resources (mejor)
try(Session session = sessionFactory.openSession()) {
    Transaction tx = session.beginTransaction();
    
    Individuo cliente = new Individuo();
    cliente.setNombre("Ana");
    cliente.setTelefono("555-9999");
    cliente.setDireccion("Calle Principal 123");
    
    session.persist(cliente);
    tx.commit();
} catch(Exception e) {
    System.err.println("Error al guardar: " + e.getMessage());
}
```

### READ (Leer)

```java
// ✅ Opción 1: Obtener por ID
try(Session session = sessionFactory.openSession()) {
    Cliente cliente = session.get(Cliente.class, 1);
    System.out.println("Cliente: " + cliente.getNombre());
}


// ✅ Opción 2: Obtener todos (HQL)
try(Session session = sessionFactory.openSession()) {
    List<Cliente> clientes = session.createQuery(
        "FROM Cliente",
        Cliente.class
    ).getResultList();
    System.out.println("Total clientes: " + clientes.size());
}


// ✅ Opción 3: Búsqueda con filtro (HQL parametrizado)
try(Session session = sessionFactory.openSession()) {
    List<Cliente> clientes = session.createQuery(
        "FROM Cliente c WHERE c.Nombre LIKE :nombre",
        Cliente.class
    ).setParameter("nombre", "%Juan%")
     .getResultList();
     
    clientes.forEach(c -> System.out.println(c.getNombre()));
}


// ✅ Opción 4: Obtener órdenes de un cliente
try(Session session = sessionFactory.openSession()) {
    Cliente cliente = session.get(Cliente.class, 1);
    
    List<Orden> ordenes = session.createQuery(
        "FROM Orden o WHERE o.cliente.Id = :clienteId",
        Orden.class
    ).setParameter("clienteId", cliente.getId())
     .getResultList();
     
    ordenes.forEach(o -> System.out.println("Orden: " + o.getId()));
}
```

### UPDATE (Actualizar)

```java
// ✅ Opción 1: Modificar dentro de sesión activa
try(Session session = sessionFactory.openSession()) {
    Transaction tx = session.beginTransaction();
    
    Cliente cliente = session.get(Cliente.class, 1);
    cliente.setNombre("Juan García");  // Cambio se detecta automáticamente
    
    tx.commit();  // UPDATE automático
}


// ✅ Opción 2: Merge (para entidades detached)
try(Session session = sessionFactory.openSession()) {
    Transaction tx = session.beginTransaction();
    
    Cliente cliente = new Cliente();  // Detached
    cliente.setId(1);
    cliente.setNombre("Juan García");
    
    session.merge(cliente);  // Reattach y actualiza
    tx.commit();
}


// ✅ Opción 3: Actualizar por HQL
try(Session session = sessionFactory.openSession()) {
    Transaction tx = session.beginTransaction();
    
    int updated = session.createQuery(
        "UPDATE Cliente c SET c.Nombre = :nombre WHERE c.Id = :id"
    ).setParameter("nombre", "Nuevo Nombre")
     .setParameter("id", 1)
     .executeUpdate();
     
    System.out.println("Registros actualizados: " + updated);
    tx.commit();
}
```

### DELETE (Eliminar)

```java
// ✅ Opción 1: Eliminar por referencia
try(Session session = sessionFactory.openSession()) {
    Transaction tx = session.beginTransaction();
    
    Cliente cliente = session.get(Cliente.class, 1);
    session.delete(cliente);
    
    tx.commit();
}


// ✅ Opción 2: Eliminar por HQL
try(Session session = sessionFactory.openSession()) {
    Transaction tx = session.beginTransaction();
    
    int deleted = session.createQuery(
        "DELETE FROM Cliente c WHERE c.Id = :id"
    ).setParameter("id", 1)
     .executeUpdate();
     
    System.out.println("Registros eliminados: " + deleted);
    tx.commit();
}


// ✅ Opción 3: Eliminar cascada
try(Session session = sessionFactory.openSession()) {
    Transaction tx = session.beginTransaction();
    
    Orden orden = session.get(Orden.class, 1);
    session.delete(orden);  // También elimina items (cascade=ALL)
    
    tx.commit();
}
```

---

## Mapeo Java-SQL

### Tabla: CLIENTES

```sql
CREATE TABLE clientes (
    id_cliente INT AUTO_INCREMENT PRIMARY KEY,
    nombre_cliente VARCHAR(150) NOT NULL,
    telefono_cliente VARCHAR(20) NOT NULL,
    direccion VARCHAR(200) NOT NULL
);
```

**Mapeo en Java:**
```java
@Entity
@Table(name = "clientes")
public class Cliente {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cliente")
    private int Id;
    
    @Column(name = "nombre_cliente", nullable = false, length = 150)
    private String Nombre;
    
    @Column(name = "telefono_cliente", nullable = false, length = 20)
    private String Telefono;
    
    @Column(name = "direccion", nullable = false, length = 200)
    private String Direccion;
}
```

| Campo SQL | Atributo Java | @Annotation |
|-----------|---------------|------------|
| `id_cliente` | `Id` | `@Id @GeneratedValue` |
| `nombre_cliente` | `Nombre` | `@Column(length=150)` |
| `telefono_cliente` | `Telefono` | `@Column(length=20)` |
| `direccion` | `Direccion` | `@Column(length=200)` |

---

### Tabla: ORDENES

```sql
CREATE TABLE ordenes (
    id_orden INT AUTO_INCREMENT PRIMARY KEY,
    fecha_orden TIMESTAMP NOT NULL,
    total_orden DECIMAL(10,2) NOT NULL,
    id_cliente INT NOT NULL,
    FOREIGN KEY (id_cliente) REFERENCES clientes(id_cliente)
);
```

**Mapeo en Java:**
```java
@Entity
@Table(name = "ordenes")
public class Orden {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_orden")
    private Integer id;
    
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fecha_orden", nullable = false)
    private Date fechaOrden;
    
    @Column(name = "total_orden", precision = 10, scale = 2)
    private BigDecimal totalOrden;
    
    @ManyToOne(optional = false)
    @JoinColumn(name = "id_cliente", nullable = false)
    private Cliente cliente;
}
```

| Campo SQL | Atributo Java | Propósito |
|-----------|---------------|----------|
| `id_orden` | `id` | Clave primaria |
| `fecha_orden` | `fechaOrden` | Timestamp (usar `@Temporal`) |
| `total_orden` | `totalOrden` | Decimal precisión (precision=10, scale=2) |
| `id_cliente` (FK) | `cliente` (objeto) | Relación ManyToOne |

---

### Tabla: ITEMS_ORDEN

```sql
CREATE TABLE items_orden (
    id_item INT AUTO_INCREMENT PRIMARY KEY,
    numero_linea INT NOT NULL,
    cantidad INT NOT NULL,
    id_orden INT NOT NULL,
    id_producto INT NOT NULL,
    FOREIGN KEY (id_orden) REFERENCES ordenes(id_orden),
    FOREIGN KEY (id_producto) REFERENCES productos(id_producto)
);
```

**Mapeo en Java:**
```java
@Entity
@Table(name = "items_orden")
public class ItemOrden {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_item")
    private Integer id;
    
    @Column(name = "numero_linea", nullable = false)
    private Integer numeroLinea;
    
    @Column(name = "cantidad", nullable = false)
    private Integer cantidad;
    
    @ManyToOne(optional = false)
    @JoinColumn(name = "id_orden", nullable = false)
    private Orden orden;
    
    @ManyToOne(optional = false)
    @JoinColumn(name = "id_producto", nullable = false)
    private Producto producto;
}
```

---

### Tabla de Herencia: PRODUCTOS

```sql
-- Tabla Principal
CREATE TABLE productos (
    id_producto INT AUTO_INCREMENT PRIMARY KEY,
    nombre_producto VARCHAR(50) NOT NULL,
    descripcion VARCHAR(200) NOT NULL,
    precioPorMenor DOUBLE NOT NULL,
    DTYPE VARCHAR(31) NOT NULL
);

-- Subclass Tables (JOINED strategy)
CREATE TABLE hardware (
    id_producto INT PRIMARY KEY,
    -- columnas específicas de hardware
    FOREIGN KEY (id_producto) REFERENCES productos(id_producto)
);

CREATE TABLE software (
    id_producto INT PRIMARY KEY,
    -- columnas específicas de software
    FOREIGN KEY (id_producto) REFERENCES productos(id_producto)
);

CREATE TABLE manual (
    id_producto INT PRIMARY KEY,
    -- columnas específicas de manual
    FOREIGN KEY (id_producto) REFERENCES productos(id_producto)
);
```

**Mapeo en Java:**
```java
@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Producto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int Id_Producto;
    
    @Column(name = "Nombre_Producto", nullable = false, length = 50)
    private String Nombre_Producto;
    
    @Column(name = "Descripcion", nullable = false, length = 200)
    private String Descripcion;
    
    @Column(name = "precioPorMenor", nullable = false)
    private double precioPorMenor;
}

// Subclases
@Entity
@Table(name = "hardware")
public class Hardware extends Producto { }

@Entity
@Table(name = "software")
public class Software extends Producto { }

@Entity
@Table(name = "manual")
public class Manual extends Producto { }
```

---

## Resumen Visual de Anotaciones

```
┌─────────────────────────────────────────────────────────┐
│  Anotaciones de MAPEO                                  │
├─────────────────────────────────────────────────────────┤
│  @Entity          → Clase es entidad persistente        │
│  @Table           → Especifica nombre de tabla          │
│  @Column          → Mapea a columna específica          │
│  @Id              → Clave primaria                      │
│  @GeneratedValue  → Auto-genera valor (IDENTITY)       │
└─────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────┐
│  Anotaciones de RELACIONES                             │
├─────────────────────────────────────────────────────────┤
│  @ManyToOne       → Muchos-a-Uno (FK)                  │
│  @OneToMany       → Uno-a-Muchos (reverso)             │
│  @JoinColumn      → Especifica columna FK              │
│  @Temporal        → Mapea Date/Time                    │
│  cascade          → Propagar operaciones (ALL)         │
│  orphanRemoval    → Eliminar registros huérfanos       │
└─────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────┐
│  Anotaciones de HERENCIA                               │
├─────────────────────────────────────────────────────────┤
│  @Inheritance     → Especifica estrategia              │
│  InheritanceType.JOINED → Tabla separada por tipo      │
│  InheritanceType.SINGLE_TABLE → Una tabla con DTYPE    │
│  @DiscriminatorColumn → Columna de tipo                │
└─────────────────────────────────────────────────────────┘
```

---

## Caso de Uso Completo: Sistema de Órdenes

### Escenario
- Cliente "Acme Corp" quiere hacer un pedido
- Quiere 5 unidades de Hardware y 3 de Software
- Sistema debe recalcular el total

### Código

```java
@Service
public class OrdenService {
    
    private final OrdenDao ordenDao;
    private final ClienteDao clienteDao;
    private final ProductoDao productoDao;
    
    public void crearOrdenCompleta(int clienteId, List<ItemPedido> items) {
        try(Session session = sessionFactory.openSession()) {
            Transaction tx = session.beginTransaction();
            
            // 1. Obtener cliente existente
            Cliente cliente = session.get(Cliente.class, clienteId);
            if(cliente == null) throw new RuntimeException("Cliente no existe");
            
            // 2. Crear orden
            Orden orden = new Orden();
            orden.setCliente(cliente);
            orden.setFechaOrden(new Date());
            
            // 3. Crear items
            BigDecimal total = BigDecimal.ZERO;
            List<ItemOrden> itemsList = new ArrayList<>();
            
            for(ItemPedido pedido : items) {
                Producto producto = session.get(Producto.class, pedido.getProductoId());
                
                ItemOrden item = new ItemOrden();
                item.setProducto(producto);
                item.setCantidad(pedido.getCantidad());
                item.setOrden(orden);
                item.setNumeroLinea(itemsList.size() + 1);
                
                // Calcular total
                BigDecimal subtotal = BigDecimal.valueOf(
                    producto.getPrecioPorMenor() * pedido.getCantidad()
                );
                total = total.add(subtotal);
                
                itemsList.add(item);
            }
            
            // 4. Guardar orden con total calculado
            orden.setItems(itemsList);
            orden.setTotalOrden(total);
            
            session.persist(orden);
            tx.commit();
            
            System.out.println("✅ Orden creada exitosamente");
            System.out.println("Orden ID: " + orden.getId());
            System.out.println("Total: $" + total);
            
        } catch(Exception e) {
            System.err.println("❌ Error creando orden: " + e.getMessage());
            throw e;
        }
    }
}
```

---

## Conclusión

Este documento proporciona una visión visual y práctica de cómo Hibernate mapea:
- **Objetos Java** ↔ **Tablas SQL**
- **Atributos** ↔ **Columnas**
- **Relaciones entre objetos** ↔ **Claves foráneas**
- **Herencia** ↔ **Múltiples tablas**

Con esta comprensión, puedes trabajar efectivamente con Hibernate en este proyecto.
