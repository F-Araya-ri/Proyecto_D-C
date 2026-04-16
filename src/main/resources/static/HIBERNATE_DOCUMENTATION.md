# Documentación de Hibernate en Proyecto_DyC

## Índice
1. [Introducción](#introducción)
2. [Configuración de Hibernate](#configuración-de-hibernate)
3. [Entidades y Relaciones](#entidades-y-relaciones)
4. [Patrón DAO](#patrón-dao)
5. [Ciclo de Vida de Entidades](#ciclo-de-vida-de-entidades)
6. [Ejemplos de Uso](#ejemplos-de-uso)

---

## Introducción

Hibernate es un framework ORM (Object-Relational Mapping) que mapea clases Java a tablas de bases de datos. En este proyecto, se utiliza **Hibernate 6.4.4** con **Spring Boot 4.0.3** para proporcionar persistencia de datos en MySQL.

### Stack Tecnológico
- **Java**: 17
- **Hibernate**: 6.4.4.Final
- **Spring Boot**: 4.0.3
- **Base de Datos**: MySQL
- **Build**: Maven

---

## Configuración de Hibernate

### Archivo: `hibernate.cfg.xml`

```xml
<hibernate-configuration>
    <session-factory>
        <!-- Controlador JDBC -->
        <property name="hibernate.connection.driver_class">
            com.mysql.cj.jdbc.Driver
        </property>

        <!-- URL de conexión -->
        <property name="hibernate.connection.url">
            jdbc:mysql://127.0.0.1:3306/prueba
        </property>

        <!-- Credenciales -->
        <property name="hibernate.connection.username">root</property>
        <property name="hibernate.connection.password">Hmhxpv8181</property>

        <!-- Dialecto de SQL -->
        <property name="hibernate.dialect">
            org.hibernate.dialect.MySQLDialect
        </property>

        <!-- Auto-generación de esquema -->
        <property name="hibernate.hbm2ddl.auto">update</property>

        <!-- Mostrar SQL en consola -->
        <property name="hibernate.show_sql">true</property>

        <!-- Mapeo de entidades -->
        <mapping class="main.proyecto_dyc.Model.Cliente"/>
        <mapping class="main.proyecto_dyc.Model.Individuo"/>
        <mapping class="main.proyecto_dyc.Model.Compania"/>
        <mapping class="main.proyecto_dyc.Model.Orden"/>
        <mapping class="main.proyecto_dyc.Model.ItemOrden"/>
        <mapping class="main.proyecto_dyc.Model.Producto"/>
        <mapping class="main.proyecto_dyc.Model.Hardware"/>
        <mapping class="main.proyecto_dyc.Model.Software"/>
        <mapping class="main.proyecto_dyc.Model.Manual"/>
    </session-factory>
</hibernate-configuration>
```

### Clase de Configuración: `HibernateConfig.java`

```java
@Configuration
public class HibernateConfig {
    
    @Bean
    public SessionFactory sessionFactory(){
        Configuration configuration = new Configuration();
        configuration.configure("hibernate.cfg.xml");
        return configuration.buildSessionFactory();
    }
}
```

**Explicación:**
- La anotación `@Configuration` indica que esta es una clase de configuración de Spring
- El método `sessionFactory()` crea un Bean que proporciona la `SessionFactory`
- Esta factory es inyectada en los DAOs para acceder a las sesiones de Hibernate

### Propiedades Clave

| Propiedad | Valor | Significado |
|-----------|-------|-------------|
| `hibernate.hbm2ddl.auto` | `update` | Actualiza automáticamente el esquema de la BD sin perder datos |
| `hibernate.show_sql` | `true` | Imprime el SQL generado en la consola (útil para debugging) |
| `hibernate.dialect` | `MySQLDialect` | Especifica el dialecto SQL para MySQL |

---

## Entidades y Relaciones

### Diagrama de Relaciones

```
Cliente (abstracta)
  ├── Individuo
  └── Compania
      ↓ (OneToMany)
      Orden
        ↓ (OneToMany)
        ItemOrden
          ├── ManyToOne → Orden
          └── ManyToOne → Producto

Producto (abstracta)
  ├── Hardware
  ├── Software
  └── Manual
```

### Entidades Principales

#### 1. **Cliente** (Entidad Abstracta)
```java
@Entity
@Table(name = "clientes")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Cliente {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int Id;
    
    @Column(name = "direccion", nullable = false, length = 200)
    private String Direccion;
    
    @Column(name = "nombre_cliente", nullable = false, length = 150)
    private String Nombre;
    
    @Column(name = "Telefono_cliente", nullable = false, length = 20)
    private String Telefono;
    
    @OneToMany(mappedBy = "cliente", cascade = CascadeType.ALL)
    private List<Orden> ordenes;
}
```

**Características:**
- Es una clase **abstracta** (no se puede instanciar directamente)
- Usa herencia de tipo `JOINED` (genera tabla separada para subclases)
- Tiene relación `OneToMany` con `Orden`
- El atributo `mappedBy = "cliente"` indica que la relación se maneja desde el lado de `Orden`
- `cascade = CascadeType.ALL` propaga cambios a órdenes asociadas

**Subclases:**
- `Individuo`: Cliente individual
- `Compania`: Cliente empresa

#### 2. **Orden**

```java
@Entity
@Table(name = "ordenes")
public class Orden {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fecha_orden", nullable = false)
    private Date fechaOrden;

    @Column(name = "total_orden", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalOrden;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_cliente", nullable = false)
    private Cliente cliente;

    @OneToMany(mappedBy = "orden", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemOrden> items;
}
```

**Características:**
- Tabla: `ordenes`
- Relación `ManyToOne` con `Cliente` (muchas órdenes pertenecen a un cliente)
- Relación `OneToMany` con `ItemOrden` (una orden tiene muchos items)
- `orphanRemoval = true` elimina automáticamente items huérfanos

#### 3. **ItemOrden**

```java
@Entity
@Table(name = "items_orden")
public class ItemOrden {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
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

**Características:**
- Tabla intermedia que relaciona `Orden` con `Producto`
- Dos relaciones `ManyToOne` (muchos items pueden pertenecer a una orden y un producto)
- Incluye validación: cantidad debe ser > 0

#### 4. **Producto** (Entidad Abstracta)

```java
@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Producto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id_Producto", nullable = false)
    private int Id_Producto;

    @Column(name = "Nombre_Producto", nullable = false, length = 50)
    private String Nombre_Producto;

    @Column(name = "Descripcion", nullable = false, length = 200)
    private String Descripcion;

    @Column(name = "precioPorMenor", nullable = false)
    private double precioPorMenor;
}
```

**Subclases:**
- `Hardware`
- `Software`
- `Manual`

### Anotaciones Principales Usadas

| Anotación | Significado |
|-----------|------------|
| `@Entity` | Marca la clase como una entidad persistente |
| `@Table(name)` | Especifica el nombre de la tabla en la BD |
| `@Id` | Marca el campo como clave primaria |
| `@GeneratedValue(strategy)` | Genera valores automáticos (IDENTITY = autoincrement) |
| `@Column` | Mapea un atributo a una columna específica |
| `@ManyToOne` | Relación muchos-a-uno |
| `@OneToMany` | Relación uno-a-muchos |
| `@JoinColumn` | Especifica la columna de referencia |
| `@Temporal` | Mapea campos de fecha/hora |
| `@Inheritance` | Define estrategia de herencia |
| `cascade` | Propaga operaciones a entidades relacionadas |
| `orphanRemoval` | Elimina registros relacionados huérfanos |

---

## Patrón DAO

### Arquitectura DAO (Data Access Object)

```
Controller
    ↓
Service
    ↓
DAO (ClienteDao, ProductoDao, OrdenDao)
    ↓
SessionFactory
    ↓
Base de Datos
```

### Clase: `ClienteDao.java`

```java
@Repository
public class ClienteDao {
    private final SessionFactory sessionFactory;

    public ClienteDao(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    // Guardar un individuo
    public void Guardarindividuo(Individuo individuo){
        Session session = sessionFactory.openSession();
        Transaction transaction = session.beginTransaction();
        session.persist(individuo);
        transaction.commit();
        session.close();
    }

    // Guardar una compañía
    public void Guardarcompania(Compania compania){
        Session session = sessionFactory.openSession();
        Transaction transaction = session.beginTransaction();
        session.persist(compania);
        transaction.commit();
        session.close();
    }

    // Listar todos los clientes
    public List<Cliente> listar(){
        Session session = sessionFactory.openSession();
        List<Cliente> clientes = session.createQuery("FROM Cliente", Cliente.class)
                                       .getResultList();
        session.close();
        return clientes;
    }

    // Buscar cliente por ID
    public Cliente BuscarporId(int id){
        try(Session session = sessionFactory.openSession()){
            return session.get(Cliente.class, id);
        }
    }
}
```

### Conceptos Clave del DAO

#### 1. **Session (Sesión)**
- Representa una conversación entre la aplicación y la BD
- Proporciona métodos para guardar, actualizar, eliminar y consultar entidades
- Debe cerrarse después de usarla

```java
Session session = sessionFactory.openSession();
// ... usar la sesión ...
session.close();

// O usando try-with-resources (más seguro)
try(Session session = sessionFactory.openSession()){
    // ... usar la sesión ...
}
```

#### 2. **Transaction (Transacción)**
- Agrupa múltiples operaciones en una unidad atómica
- Si hay error, se revierte todo (rollback)
- Si todo va bien, se confirman los cambios (commit)

```java
Transaction transaction = session.beginTransaction();
try {
    // Operaciones de BD
    session.persist(entidad);
    transaction.commit();
} catch (Exception e) {
    transaction.rollback();
    throw e;
}
```

#### 3. **Métodos Principales**

| Método | Descripción |
|--------|------------|
| `session.persist(obj)` | Guarda una nueva entidad |
| `session.merge(obj)` | Actualiza una entidad existente |
| `session.delete(obj)` | Elimina una entidad |
| `session.get(Class, id)` | Obtiene una entidad por ID |
| `session.createQuery()` | Crea una consulta HQL |
| `session.close()` | Cierra la sesión |

---

## Ciclo de Vida de Entidades

### Estados de una Entidad

```
╔─────────╗
│ Transient (No persistida)
│ - Nueva instancia de Java
│ - Hibernate no la conoce
└─────────╘
    ↓ session.persist()
╔─────────╗
│ Persistent (Persistida)
│ - Asociada a una sesión
│ - Cambios se detectan automáticamente
└─────────╘
    ↓ session.evict() o sesión cierra
╔─────────╗
│ Detached (Desasociada)
│ - Fue persistida pero sesión cerró
│ - Cambios NO se sincronizan automáticamente
└─────────╘
```

### Ejemplo del Ciclo de Vida

```java
// 1. Transient: Nueva entidad sin sesión
Individuo individuo = new Individuo();
individuo.setNombre("Juan");

// 2. Persistent: Dentro de sesión activa
Session session = sessionFactory.openSession();
Transaction tx = session.beginTransaction();
session.persist(individuo);  // Ahora es Persistent
individuo.setNombre("Juan Perez");  // Cambio detectado
tx.commit();
session.close();

// 3. Detached: Sesión cerrada
// individuo sigue existiendo pero no está asociado a sesión
// Los cambios NO se sincronizan automáticamente
individuo.setNombre("Juan Garcia");  // Cambio NO se guarda automáticamente
```

---

## Ejemplos de Uso

### Ejemplo 1: Crear un Cliente (Individuo)

```java
@Service
public class ClienteService {
    private final ClienteDao clienteDao;

    public ClienteService(ClienteDao clienteDao) {
        this.clienteDao = clienteDao;
    }

    public void crearIndividuo(String nombre, String telefono, String direccion) {
        Individuo individuo = new Individuo();
        individuo.setNombre(nombre);
        individuo.setTelefono(telefono);
        individuo.setDireccion(direccion);
        
        clienteDao.Guardarindividuo(individuo);
    }
}
```

**Flujo:**
1. Crear instancia de `Individuo` (Transient)
2. Establecer propiedades
3. Pasar al DAO que maneja la persistencia
4. El DAO abre sesión, inicia transacción, persiste y confirma

### Ejemplo 2: Listar Clientes

```java
public List<Cliente> obtenerTodos() {
    return clienteDao.listar();
}

// Uso en Controller:
@GetMapping("/clientes")
public List<Cliente> listar() {
    return clienteService.obtenerTodos();
}
```

**Flujo:**
1. DAO abre sesión
2. Ejecuta query HQL: `FROM Cliente`
3. Retorna lista de clientes
4. Sesión se cierra

### Ejemplo 3: Buscar Cliente por ID

```java
public Cliente obtenerPorId(int id) {
    return clienteDao.BuscarporId(id);
}

// Con try-with-resources:
public Cliente BuscarporId(int id) {
    try(Session session = sessionFactory.openSession()) {
        return session.get(Cliente.class, id);
    }
}
```

### Ejemplo 4: Crear una Orden (Relación OneToMany)

```java
public void crearOrden(int clienteId, List<ItemOrdenDTO> items) {
    Session session = sessionFactory.openSession();
    Transaction tx = session.beginTransaction();
    
    try {
        // Obtener cliente
        Cliente cliente = session.get(Cliente.class, clienteId);
        
        // Crear orden
        Orden orden = new Orden();
        orden.setCliente(cliente);
        orden.setFechaOrden(new Date());
        orden.setTotalOrden(BigDecimal.ZERO);
        
        // Crear items
        List<ItemOrden> itemsList = new ArrayList<>();
        for (ItemOrdenDTO dto : items) {
            ItemOrden item = new ItemOrden();
            item.setProducto(session.get(Producto.class, dto.getProductoId()));
            item.setCantidad(dto.getCantidad());
            item.setOrden(orden);
            itemsList.add(item);
        }
        
        orden.setItems(itemsList);
        session.persist(orden);  // Cascade persiste los items
        
        tx.commit();
    } catch (Exception e) {
        tx.rollback();
        throw e;
    } finally {
        session.close();
    }
}
```

---

## Mejores Prácticas

### ✅ Hacer

1. **Usar try-with-resources para sesiones**
   ```java
   try(Session session = sessionFactory.openSession()){
       // código
   }
   ```

2. **Manejar excepciones y rollback**
   ```java
   try {
       tx.commit();
   } catch (Exception e) {
       tx.rollback();
   }
   ```

3. **Cerrar recursos explícitamente**
   ```java
   session.close();
   ```

### ❌ Evitar

1. **No cerrar sesiones** → Pérdida de recursos
2. **No usar transacciones** → Inconsistencia de datos
3. **Mantener sesiones abiertas demasiado tiempo** → Problemas de memory leak
4. **Modificar entidades detached sin reattach** → Cambios no se guardan

---

## Resolución de Problemas Comunes

### Problema: LazyInitializationException
**Causa:** Acceder a colecciones lazy después de cerrar sesión
**Solución:**
```java
// Dentro de sesión activa:
cliente.getOrdenes().size();  // ✅ Funciona

// Después de cerrar sesión:
cliente.getOrdenes().size();  // ❌ Falla

// Solución: Eager loading
@OneToMany(fetch = FetchType.EAGER)
private List<Orden> ordenes;
```

### Problema: identificador de objeto anulado
**Causa:** Intentar guardar entidad sin ID válido
**Solución:**
```java
// Asegurar que la entidad tiene un ID válido
// O usar @GeneratedValue para autogeneración
```

### Problema: SQL no se ejecuta
**Causa:** Sesión no se cierra o transacción no se confirma
**Solución:**
```java
// Siempre:
tx.commit();  // Confirmar cambios
session.close();  // Cerrar sesión
```

---

## Consultas HQL (Hibernate Query Language)

HQL es similar a SQL pero trabaja con objetos Java, no con tablas.

### Ejemplos

```java
// 1. Obtener todos los clientes
List<Cliente> clientes = session.createQuery("FROM Cliente", Cliente.class)
                                .getResultList();

// 2. Con filtro
List<Cliente> clientes = session.createQuery(
    "FROM Cliente c WHERE c.Nombre = :nombre", 
    Cliente.class
).setParameter("nombre", "Juan").getResultList();

// 3. Contar clientes
Long count = session.createQuery(
    "SELECT COUNT(c) FROM Cliente c", 
    Long.class
).getSingleResult();

// 4. Obtener órdenes de un cliente
List<Orden> ordenes = session.createQuery(
    "FROM Orden o WHERE o.cliente.Id = :id", 
    Orden.class
).setParameter("id", clienteId).getResultList();
```

---

## Conclusión

Hibernate en este proyecto proporciona:
- **Persistencia transparente** de objetos Java
- **Abstracción de la BD** (cambiar a otra BD es más fácil)
- **Relaciones automáticas** entre entidades
- **Seguridad contra SQL injection** (vía queries parametrizadas)
- **Gestión automática de ciclos de vida** de entidades

El patrón DAO centraliza el acceso a datos, manteniendo los Controllers y Services enfocados en lógica de negocio.
