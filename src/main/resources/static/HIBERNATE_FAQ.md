# FAQ: Preguntas Frecuentes sobre Hibernate en Proyecto_DyC

## P1: ¿Qué es Hibernate?

**R:** Hibernate es un ORM (Object-Relational Mapping) que actúa como intermediario entre código Java y la base de datos. En lugar de escribir SQL manualmente, defines clases Java y Hibernate maneja la conversión entre objetos y registros de BD.

```java
// Sin Hibernate (SQL manual)
String sql = "SELECT * FROM clientes WHERE id = ?";
ResultSet rs = connection.executeQuery(sql, 1);
// ... procesar rs ...

// Con Hibernate (OOP)
Cliente cliente = session.get(Cliente.class, 1);
```

---

## P2: ¿Para qué sirven los DAOs si ya existe Hibernate?

**R:** Los DAOs (Data Access Objects) son una capa de abstracción que encapsulan la lógica de acceso a datos. Ventajas:

1. **Reutilización**: Métodos comunes en un lugar
2. **Mantenibilidad**: Cambios centralizados
3. **Testabilidad**: Fácil mockear para tests
4. **Separación de responsabilidades**: Controllers no conocen Hibernate

```java
// Sin DAO (acoplado)
@Controller
public class ClienteController {
    @GetMapping("/{id}")
    public Cliente obtener(@PathVariable int id) {
        Session session = sessionFactory.openSession();  // ❌ Lógica BD en controller
        return session.get(Cliente.class, id);
    }
}

// Con DAO (desacoplado)
@Controller
public class ClienteController {
    @Autowired
    private ClienteService service;
    
    @GetMapping("/{id}")
    public Cliente obtener(@PathVariable int id) {
        return service.obtenerCliente(id);  // ✅ Service maneja BD
    }
}
```

---

## P3: ¿Cuál es la diferencia entre persist() y merge()?

**R:**

| Operación | Uso | Caso de uso |
|-----------|-----|-----------|
| `session.persist()` | Para entidades **nuevas** | Primera vez que guardas |
| `session.merge()` | Para entidades **existentes/detached** | Actualizar entidad guardada |

```java
// persist() - Entidad nueva
Individuo nuevo = new Individuo();
nuevo.setNombre("Juan");
session.persist(nuevo);  // ✅ Correcto

// merge() - Entidad existente
Individuo existente = new Individuo();
existente.setId(1);  // Existe en BD
existente.setNombre("Juan García");
session.merge(existente);  // ✅ Correcto

// Error común
Cliente cliente = new Cliente();  // Sin ID = nueva
session.merge(cliente);  // ❌ Problema: Hibernate no sabe si es nueva
```

---

## P4: ¿Por qué obtengo LazyInitializationException?

**R:** Ocurre cuando intentas acceder a una colección lazy después de cerrar la sesión.

```java
// ❌ Error
try(Session session = sessionFactory.openSession()) {
    Cliente cliente = session.get(Cliente.class, 1);
    session.close();  // Sesión cierra
}
// Aquí la sesión está cerrada
System.out.println(cliente.getOrdenes().size());  // ❌ LazyInitializationException


// ✅ Solución 1: Acceder dentro de sesión
try(Session session = sessionFactory.openSession()) {
    Cliente cliente = session.get(Cliente.class, 1);
    System.out.println(cliente.getOrdenes().size());  // ✅ Funciona
}


// ✅ Solución 2: Eager loading
@OneToMany(fetch = FetchType.EAGER)  // Carga automáticamente
private List<Orden> ordenes;


// ✅ Solución 3: Inicializar en sesión activa
try(Session session = sessionFactory.openSession()) {
    Cliente cliente = session.get(Cliente.class, 1);
    Hibernate.initialize(cliente.getOrdenes());  // Fuerza la carga
}
```

---

## P5: ¿Qué significa DTYPE en las tablas?

**R:** DTYPE es una columna discriminadora usada en herencia `JOINED`. Indica el tipo real de la entidad.

```sql
-- Tabla CLIENTES
id_cliente | nombre | DTYPE
1          | Juan   | Individuo
2          | Acme   | Compania


-- Tabla INDIVIDUO
id_cliente
1  (referencia a cliente con id=1)


-- Tabla COMPANIA
id_cliente
2  (referencia a cliente con id=2)
```

```java
// Hibernate usa DTYPE para saber qué fila es Individuo y cuál Compania
List<Cliente> clientes = session.createQuery("FROM Cliente", Cliente.class)
                                .getResultList();

clientes.get(0) instanceof Individuo  // true
clientes.get(1) instanceof Compania   // true
```

---

## P6: ¿Qué diferencia hay entre OneToMany y ManyToOne?

**R:**

```
OneToMany: UNO tiene MUCHOS
┌─────────────┐
│  Cliente    │ (1)
│  id = 1     │
└──────┬──────┘
       │ OneToMany
       │
       ├─ Orden 1
       ├─ Orden 2  (Muchos)
       └─ Orden 3


ManyToOne: MUCHOS pertenecen a UNO
┌──────────────┐
│ Orden 1      │
│ cliente_id=1 │──────═
└──────────────┘      │ ManyToOne
                      │
┌──────────────┐      │
│ Orden 2      │      │
│ cliente_id=1 │──────┤─→ Cliente 1
└──────────────┘      │
                      │
┌──────────────┐      │
│ Orden 3      │      │
│ cliente_id=1 │──────╘
└──────────────┘
```

```java
// En Cliente
@OneToMany(mappedBy = "cliente")
private List<Orden> ordenes;  // Muchas órdenes

// En Orden
@ManyToOne
@JoinColumn(name = "id_cliente")
private Cliente cliente;  // Un cliente

// Ambas representan la MISMA RELACIÓN en la BD
```

---

## P7: ¿Qué es mappedBy y para qué sirve?

**R:** `mappedBy` indica que la relación se maneja desde el otro lado (no genera FK en esta tabla).

```java
// Cliente.java
@OneToMany(mappedBy = "cliente")  // mappedBy = nombre del atributo en Orden
private List<Orden> ordenes;

// Orden.java
@ManyToOne
@JoinColumn(name = "id_cliente")  // Esta es la que tiene la FK
private Cliente cliente;
```

```sql
-- genera solo UNA FK en tabla ORDENES
CREATE TABLE ordenes (
    id_orden INT PRIMARY KEY,
    id_cliente INT,  -- ← FK aquí
    FOREIGN KEY (id_cliente) REFERENCES clientes(id_cliente)
);

-- NO genera FK en CLIENTES porque mappedBy = "cliente"
```

```java
// El lado con mappedBy es "solo lectura" en la relación
Cliente cliente = session.get(Cliente.class, 1);
cliente.getOrdenes();  // ✅ Lee las órdenes asociadas

// Para crear la asociación, asignas desde el lado ManyToOne
Orden orden = new Orden();
orden.setCliente(cliente);  // ✅ Así se crea la relación
session.persist(orden);
```

---

## P8: ¿Qué es cascade y orphanRemoval?

**R:**

**Cascade:** Propaga operaciones a entidades relacionadas

```java
@OneToMany(cascade = CascadeType.ALL)
private List<ItemOrden> items;

// Si hago:
session.delete(orden);  // ✅ También elimina items

// Sin cascade:
// session.delete(orden);  // ❌ Error: "items aún referencia a orden"
```

**OrphanRemoval:** Elimina registros sin referencia

```java
@OneToMany(orphanRemoval = true)
private List<ItemOrden> items;

// Si hago:
orden.getItems().remove(0);  // Saco el primer item
session.flush();  // ✅ El item se elimina de la BD automáticamente

// Sin orphanRemoval:
// orden.getItems().remove(0);  // ❌ Item sigue en BD, solo sin referencia
```

---

## P9: ¿Cómo escribe Hibernate el SQL?

**R:**

En `hibernate.cfg.xml` hay:
```xml
<property name="hibernate.show_sql">true</property>
```

Esto imprime en consola el SQL generado:

```
Hibernate: select 
    c1_0.id_cliente,
    c1_0.nombre_cliente,
    c1_0.telefono_cliente,
    c1_0.direccion 
from clientes c1_0

Hibernate: select 
    o1_0.id_orden,
    o1_0.fecha_orden,
    o1_0.total_orden,
    o1_0.id_cliente 
from ordenes o1_0 
where o1_0.id_cliente=?
```

Hibernate traduce HQL (tu código) a SQL (para la BD).

---

## P10: ¿Cuál es el ciclo de vida de una entidad?

**R:**

```
┌──────────────────────────────────────┐
│ 1. TRANSIENT (Nueva)                 │
│    Instancia Java sin sesión         │
│    Cliente c = new Cliente();         │
└─────────────┬────────────────────────┘
              │ session.persist()
              ↓
┌──────────────────────────────────────┐
│ 2. PERSISTENT (Persistida)           │
│    Asociada a sesión activa          │
│    Cambios se detectan automáticamente│
│    session.persist(c);               │
└─────────────┬────────────────────────┘
              │ session.close() o
              │ session.evict()
              ↓
┌──────────────────────────────────────┐
│ 3. DETACHED (Desasociada)            │
│    Fue persistida pero sesión cerró  │
│    Cambios NO se sincronizan         │
│    c.setNombre("nuevo");  // ❌      │
└──────────────────────────────────────┘
              │
     ┌────────┤ session.merge()
     │        │
     ↓        ↓
  PERSISTENT (nuevamente unida)
```

---

## P11: ¿Por qué obtengo "Session is closed"?

**R:** Intentas usar una sesión cerrada.

```java
// ❌ Error
Session session = sessionFactory.openSession();
session.close();
session.get(Cliente.class, 1);  // ❌ Session is closed


// ✅ Correcto: No cerrar prematuramente
Session session = sessionFactory.openSession();
Cliente cliente = session.get(Cliente.class, 1);
session.close();


// ✅ Mejor: try-with-resources
try(Session session = sessionFactory.openSession()) {
    Cliente cliente = session.get(Cliente.class, 1);
}  // Se cierra automáticamente aquí
```

---

## P12: ¿Cómo hago una consulta con filtro?

**R:** Usa HQL (Hibernate Query Language) parametrizado:

```java
// ❌ Vulnerable a SQL injection
String nombre = "'; DROP TABLE clientes; --";
List list = session.createQuery("FROM Cliente WHERE Nombre = '" + nombre + "'").getResultList();


// ✅ Seguro con parámetros
List<Cliente> clientes = session.createQuery(
    "FROM Cliente WHERE Nombre = :nombre",
    Cliente.class
).setParameter("nombre", "%Juan%")
 .getResultList();


// ✅ Otro ejemplo: Filtrar por rango
List<Orden> ordenes = session.createQuery(
    "FROM Orden WHERE totalOrden > :minimo AND totalOrden < :maximo",
    Orden.class
).setParameter("minimo", BigDecimal.valueOf(100))
 .setParameter("maximo", BigDecimal.valueOf(1000))
 .getResultList();
```

---

## P13: ¿Cómo cuento registros?

**R:**

```java
// Opción 1: Contar todos
Long total = session.createQuery(
    "SELECT COUNT(c) FROM Cliente c",
    Long.class
).getSingleResult();

System.out.println("Total clientes: " + total);


// Opción 2: Contar con filtro
Long count = session.createQuery(
    "SELECT COUNT(o) FROM Orden o WHERE o.cliente.Id = :clienteId",
    Long.class
).setParameter("clienteId", 1)
 .getSingleResult();

System.out.println("Órdenes del cliente: " + count);
```

---

## P14: ¿Qué pasa si elimino un cliente que tiene órdenes?

**R:** Depende de cómo esté configurada la relación:

```java
// Con cascade = CascadeType.ALL
@OneToMany(cascade = CascadeType.ALL)
private List<Orden> ordenes;

// Si elimino cliente:
session.delete(cliente);  // ✅ También elimina órdenes

// Sin cascade
@OneToMany
private List<Orden> ordenes;

// Si elimino cliente:
session.delete(cliente);  // ❌ Falla: órdenes aún referencia a cliente
```

---

## P15: ¿Cómo realizo transacciones seguras?

**R:**

```java
Session session = sessionFactory.openSession();
Transaction tx = session.beginTransaction();

try {
    // Múltiples operaciones
    session.persist(cliente1);
    session.persist(cliente2);
    session.delete(clienteAntiguo);
    
    tx.commit();  // ✅ Si todo va bien, confirma
    System.out.println("✅ Transacción exitosa");
    
} catch(Exception e) {
    tx.rollback();  // ❌ Si hay error, revierte todo
    System.err.println("❌ Error: " + e.getMessage());
    throw e;
    
} finally {
    session.close();  // Siempre cerrar
}
```

**O más seguro con try-with-resources:**

```java
try(Session session = sessionFactory.openSession()) {
    Transaction tx = session.beginTransaction();
    
    try {
        // Operaciones
        session.persist(cliente);
        tx.commit();
    } catch(Exception e) {
        tx.rollback();
        throw e;
    }
}  // Session se cierra automáticamente
```

---

## P16: ¿Qué es FetchType.LAZY vs FetchType.EAGER?

**R:**

```java
// LAZY (default): Carga solo cuando accedes
@OneToMany(fetch = FetchType.LAZY)
private List<Orden> ordenes;

Cliente cliente = session.get(Cliente.class, 1);
// Aquí ordenes aún NO se cargó

cliente.getOrdenes().size();  // Aquí SÍ se carga (query adicional)


// EAGER: Carga inmediatamente
@OneToMany(fetch = FetchType.EAGER)
private List<Orden> ordenes;

Cliente cliente = session.get(Cliente.class, 1);
// Aquí ordenes YA se cargó (una query más)

cliente.getOrdenes().size();  // Ya está en memoria
```

**Impacto en performance:**
- LAZY: Menos queries iniciales, pero más queries siguientes
- EAGER: Query más grande inicial, pero sin queries adicionales

```java
// Ver en consola:
// LAZY:
// SELECT * FROM clientes WHERE id=1
// SELECT * FROM ordenes WHERE id_cliente=1  ← carga cuando accede

// EAGER:
// SELECT c.*, o.* FROM clientes c LEFT JOIN ordenes o WHERE c.id=1
```

---

## P17: ¿Cómo evito que se modifique una entidad detached?

**R:**

```java
// ❌ Problema: Cambios en entidad detached
Cliente cliente = session.get(Cliente.class, 1);
session.close();  // sesión cierra

cliente.setNombre("Modificado");  // Cambio NO se guarda automáticamente


// ✅ Solución 1: Usar merge
try(Session session = sessionFactory.openSession()) {
    Transaction tx = session.beginTransaction();
    
    // cliente es detached (de sesión anterior)
    Cliente clienteActual = session.merge(cliente);
    clienteActual.setNombre("Modificado");
    
    tx.commit();  // ✅ Cambio se guarda
}


// ✅ Solución 2: Recargar desde BD
try(Session session = sessionFactory.openSession()) {
    Transaction tx = session.beginTransaction();
    
    Cliente clienteActual = session.get(Cliente.class, cliente.getId());
    clienteActual.setNombre("Modificado");
    
    tx.commit();  // ✅ Cambio se guarda
}
```

---

## P18: ¿Por qué necesito las anotaciones JAK de Jakarta?

**R:** Hibernate usa el estándar JPA (Jakarta Persistence API). Las anotaciones vienen de `jakarta.persistence.*`

```java
import jakarta.persistence.*;  // ← Correcto para Hibernate 6.x

@Entity        // De jakarta
@Table         // De jakarta
@Column        // De jakarta
@Id            // De jakarta
```

**Versiones antiguas usaban:**
```java
import javax.persistence.*;  // ← Antiguo (pre-Java EE)

// En Hibernate 6.x, cambió a:
import jakarta.persistence.*;  // ← Nuevo (Jakarta EE)
```

---

## P19: ¿Cómo debug las queries generadas?

**R:**

```xml
<!-- En hibernate.cfg.xml -->
<property name="hibernate.show_sql">true</property>
<property name="hibernate.format_sql">true</property>
<property name="hibernate.use_sql_comments">true</property>
```

O en `application.properties`:
```properties
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.properties.hibernate.use_sql_comments=true
```

Output mejorado:
```sql
/* load main.proyecto_dyc.Model.Cliente */
select 
    c1_0.id_cliente,
    c1_0.nombre_cliente,
    c1_0.telefono_cliente,
    c1_0.direccion 
from clientes c1_0 
where c1_0.id_cliente=?
```

---

## P20: ¿Qué pasa con la herencia JOINED?

**R:**

Cada clase en la jerarquía tiene su propia tabla:

```sql
-- Tabla padre
CREATE TABLE clientes (
    id_cliente INT PRIMARY KEY,
    nombre VARCHAR(150),
    DTYPE VARCHAR(31)  -- Discriminador
);

-- Tabla hija 1
CREATE TABLE individuo (
    id_cliente INT PRIMARY KEY,
    -- columnas específicas de Individuo
    FOREIGN KEY (id_cliente) REFERENCES clientes(id_cliente)
);

-- Tabla hija 2
CREATE TABLE compania (
    id_cliente INT PRIMARY KEY,
    -- columnas específicas de Compania
    FOREIGN KEY (id_cliente) REFERENCES clientes(id_cliente)
);
```

Cuando guardas:
```java
Individuo ind = new Individuo();
ind.setNombre("Juan");
session.persist(ind);

// Genera:
// INSERT INTO clientes (nombre, DTYPE) VALUES ('Juan', 'Individuo')
// INSERT INTO individuo (id_cliente) VALUES (1)
```

---

## Conclusión

Estas preguntas cubren los conceptos más importantes de Hibernate. Con esta información deberías poder:
- Entender cómo funciona Hibernate en este proyecto
- Explicar las relaciones entre entidades
- Evitar problemas comunes
- Escribir código con Hibernate de forma segura
