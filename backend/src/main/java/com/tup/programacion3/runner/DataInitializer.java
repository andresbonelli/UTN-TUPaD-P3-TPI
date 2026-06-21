package com.tup.programacion3.runner;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.tup.programacion3.model.entities.Categoria;
import com.tup.programacion3.model.entities.Pedido;
import com.tup.programacion3.model.entities.Producto;
import com.tup.programacion3.model.entities.Usuario;
import com.tup.programacion3.model.enums.Estado;
import com.tup.programacion3.model.enums.FormaPago;
import com.tup.programacion3.model.enums.Rol;
import com.tup.programacion3.repository.CategoriaRepository;
import com.tup.programacion3.repository.PedidoRepository;
import com.tup.programacion3.repository.ProductoRepository;
import com.tup.programacion3.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@Profile("dev")
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;
    private final PedidoRepository pedidoRepository;
    private final PasswordEncoder passwordEncoder;
    private final ResourceLoader resourceLoader;

    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (categoriaRepository.count() == 0) {
            log.info("Cargando datos de prueba...");

            Map<Long, Categoria> categorias = loadCategorias();
            Map<Long, Producto> productos = loadProductos(categorias);
            Map<Long, Usuario> usuarios = loadUsuarios();
            loadPedidos(usuarios, productos);

            log.info("Datos de prueba cargados exitosamente.");
        } else {
            log.info("Ya existen registros en la base. Omitiendo carga de datos de prueba.");
        }
    }

    private Map<Long, Categoria> loadCategorias() throws Exception {
        Map<Long, Categoria> mapaCategorias = new HashMap<>();
        List<CategoriaJson> categoriasJson = readJson("data/categorias.json", new TypeReference<>() {});

        for (CategoriaJson cJson : categoriasJson) {
            Categoria categoria = Categoria.builder()
                    .nombre(cJson.nombre())
                    .descripcion(cJson.descripcion())
                    .build();
            Categoria saved = categoriaRepository.save(categoria);
            mapaCategorias.put(cJson.id(), saved);
        }
        log.info("Categorias cargadas: {}", mapaCategorias.size());
        return mapaCategorias;
    }

    private Map<Long, Producto> loadProductos(Map<Long, Categoria> categorias) throws Exception {
        Map<Long, Producto> mapaProductos = new HashMap<>();
        List<ProductoJson> productosJson = readJson("data/productos.json", new TypeReference<>() {});

        for (ProductoJson pJson : productosJson) {
            Producto producto = Producto.builder()
                    .nombre(pJson.nombre())
                    .precio(pJson.precio())
                    .descripcion(pJson.descripcion())
                    .stock(pJson.stock())
                    .imagen(pJson.imagen())
                    .disponible(pJson.disponible())
                    .categoria(categorias.get(pJson.categoria.getId()))
                    .build();
            Producto saved = productoRepository.save(producto);
            mapaProductos.put(pJson.id(), saved);
        }
        log.info("Productos cargados: {}", mapaProductos.size());
        return mapaProductos;
    }

    private Map<Long, Usuario> loadUsuarios() throws Exception {
        Map<Long, Usuario> mapaUsuarios = new HashMap<>();
        List<UsuarioJson> usuariosJson = readJson("data/usuarios.json", new TypeReference<>() {});

        for (UsuarioJson uJson : usuariosJson) {
            Usuario usuario = Usuario.builder()
                    .nombre(uJson.nombre())
                    .apellido(uJson.apellido())
                    .mail(uJson.mail())
                    .celular(uJson.celular())
                    .hashClave(passwordEncoder.encode(uJson.password()))
                    .rol(uJson.rol())
                    .build();
            Usuario saved = usuarioRepository.save(usuario);
            mapaUsuarios.put(uJson.id(), saved);
        }
        log.info("Usuarios cargados: {}", mapaUsuarios.size());
        return mapaUsuarios;
    }

    private void loadPedidos(Map<Long, Usuario> usuarios, Map<Long, Producto> productos) throws Exception {
        List<PedidoJson> pedidosJson = readJson("data/pedidos.json", new TypeReference<>() {});

        for (PedidoJson pJson : pedidosJson) {
            Pedido pedido = Pedido.builder()
                    .usuario(usuarios.get(pJson.usuarioDto.getId()))
                    .formaPago(pJson.formaPago())
                    .estado(pJson.estado())
                    .fecha(pJson.fecha())
                    .build();

            for (DetallePedidoJson dJson : pJson.detalles()) {
                Producto producto = productos.get(dJson.producto.getId());
                pedido.addDetallePedido(dJson.cantidad(), producto);
            }
            pedidoRepository.save(pedido);
        }
        log.info("Pedidos cargados: {}", pedidosJson.size());
    }

    private <T> T readJson(String path, TypeReference<T> typeReference) throws Exception {
        Resource resource = resourceLoader.getResource("classpath:" + path);
        try (InputStream inputStream = resource.getInputStream()) {
            return mapper.readValue(inputStream, typeReference);
        }
    }

    // Records para Deserialización ---
    private record CategoriaJson(Long id, String nombre, String descripcion) {}
    private record ProductoJson(Long id, String nombre, String descripcion, BigDecimal precio, int stock, String imagen, boolean disponible, Categoria categoria) {}
    private record UsuarioJson(Long id, String nombre, String apellido, String mail, String celular, String password, Rol rol) {}
    private record PedidoJson(Long id, Usuario usuarioDto, FormaPago formaPago, Estado estado, LocalDate fecha, List<DetallePedidoJson> detalles) {}
    private record DetallePedidoJson(Producto producto, int cantidad) {}
}