package com.repaso.examen.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.repaso.examen.domain.entity.Category;
import com.repaso.examen.domain.entity.Product;
import com.repaso.examen.domain.entity.Supplier;

/**
 * "Base de datos" en memoria. YA ESTÁ HECHA. Puedes AÑADIRLE métodos nuevos si los necesitas, pero
 * no cambiar ni quitar los que tiene (los tests usan {@code reset}, {@code findById}, {@code count}, {@code delete}...).
 * Empieza con 5 productos (ids 1 a 5).
 *
 * Guarda sus propias entidades y devuelve siempre COPIAS: lo que devuelven {@code findAll},
 * {@code findById} y {@code save} es un objeto independiente. Modificarlo (por ejemplo con un mapper)
 * NO cambia lo almacenado: para guardar los cambios de un producto que ya existe hay que llamar a
 * {@link #save(Product)} con ese producto (con su id).
 */
@Repository
public class ProductRepository {

    private final List<Product> products = new ArrayList<>();
    private long nextId;

    public ProductRepository() {
        reset();
    }

    public synchronized void reset() {
        products.clear();
        nextId = 1;
        save(product("Portátil 14\"", "Ultraligero, 16 GB de RAM", "799.00", 8, Category.ELECTRONICS,
                new Supplier("TecnoMayor", "ventas@tecnomayor.com", "28001"), "610.00"));
        save(product("Silla de oficina", "Ergonómica con reposabrazos", "129.90", 15, Category.HOME,
                new Supplier("Muebles Norte", "info@mueblesnorte.com", "48001"), "80.00"));
        save(product("El Quijote", "Edición de bolsillo", "19.95", 30, Category.BOOKS,
                new Supplier("Distribuidora Letras", "pedidos@letras.com", "08001"), "9.50"));
        save(product("Sudadera con capucha", "Algodón 100 %", "34.50", 0, Category.CLOTHING,
                new Supplier("Textiles Sur", "ventas@textilessur.com", "41001"), "15.00"));
        save(product("Altavoz inteligente", "Con asistente de voz", "59.00", 12, Category.ELECTRONICS,
                new Supplier("TecnoMayor", "ventas@tecnomayor.com", "28001"), "35.00"));
    }

    private static Product product(String name, String description, String price, int stock, Category category,
                                   Supplier supplier, String internalCost) {
        Product p = new Product();
        p.setName(name);
        p.setDescription(description);
        p.setPrice(new BigDecimal(price));
        p.setStock(stock);
        p.setCategory(category);
        p.setSupplier(supplier);
        p.setInternalCost(new BigDecimal(internalCost));
        p.setCreatedAt(LocalDateTime.of(2026, 1, 15, 10, 0));
        return p;
    }

    public synchronized List<Product> findAll() {
        return products.stream().map(ProductRepository::copy).toList();
    }

    public synchronized Optional<Product> findById(long id) {
        return products.stream().filter(p -> p.getId() == id).findFirst().map(ProductRepository::copy);
    }

    /** ¿Hay ya un producto con ese nombre (sin distinguir mayúsculas)? */
    public synchronized boolean existsByName(String name) {
        return products.stream().anyMatch(p -> p.getName().equalsIgnoreCase(name));
    }

    public synchronized long count() {
        return products.size();
    }

    /**
     * Guarda un producto y devuelve una copia de lo guardado.
     * <ul>
     *   <li>Si {@code product.getId()} es {@code null}: es nuevo, se le asigna el siguiente id.</li>
     *   <li>Si trae id: sustituye al producto almacenado con ese id (actualización).</li>
     * </ul>
     *
     * @throws IllegalArgumentException si trae un id que no existe
     */
    public synchronized Product save(Product product) {
        Product stored = copy(product);
        if (stored.getId() == null) {
            stored.setId(nextId++);
            products.add(stored);
        } else {
            int index = indexOf(stored.getId());
            if (index < 0) {
                throw new IllegalArgumentException("No existe el producto " + stored.getId());
            }
            products.set(index, stored);
        }
        return copy(stored);
    }

    private int indexOf(long id) {
        for (int i = 0; i < products.size(); i++) {
            if (products.get(i).getId() == id) {
                return i;
            }
        }
        return -1;
    }

    /** Copia en profundidad (incluido el proveedor). */
    private static Product copy(Product p) {
        Product c = new Product();
        c.setId(p.getId());
        c.setName(p.getName());
        c.setDescription(p.getDescription());
        c.setPrice(p.getPrice());
        c.setStock(p.getStock());
        c.setCategory(p.getCategory());
        c.setSupplier(p.getSupplier() == null ? null
                : new Supplier(p.getSupplier().getName(), p.getSupplier().getEmail(), p.getSupplier().getZipCode()));
        c.setInternalCost(p.getInternalCost());
        c.setCreatedAt(p.getCreatedAt());
        return c;
    }

    /** {@code true} si borró algo, {@code false} si el id no existía. */
    public synchronized boolean delete(long id) {
        return products.removeIf(p -> p.getId() == id);
    }
}
