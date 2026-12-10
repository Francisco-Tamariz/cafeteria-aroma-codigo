package com.cafeteria.rest;

import com.cafeteria.entity.CategoriaProducto;
import com.cafeteria.entity.Cliente;
import com.cafeteria.entity.DetallePedido;
import com.cafeteria.entity.Empleado;
import com.cafeteria.entity.EstadoPedido;
import com.cafeteria.entity.Pedido;
import com.cafeteria.entity.Producto;
import com.cafeteria.rest.dto.ApiError;
import com.cafeteria.rest.dto.CrearPedidoRequest;
import com.cafeteria.rest.dto.EstadoPedidoRequest;
import com.cafeteria.rest.dto.PedidoDTO;
import com.cafeteria.rest.dto.ProductoDTO;
import com.cafeteria.service.ItemPedidoRequest;
import com.cafeteria.service.PedidoService;
import com.cafeteria.service.ProductoService;
import com.cafeteria.validation.BusinessException;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.core.Application;
import jakarta.ws.rs.core.CacheControl;
import jakarta.ws.rs.core.EntityTag;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.Link;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.NewCookie;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;
import jakarta.ws.rs.core.Variant;
import jakarta.ws.rs.ext.RuntimeDelegate;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.annotation.Annotation;
import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletionStage;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RestLayerTest {

    @Mock private ProductoService productoService;
    @Mock private PedidoService pedidoService;

    @InjectMocks private ProductoRestResource productoResource;
    @InjectMocks private PedidoRestResource pedidoResource;

    @BeforeAll
    static void registerRuntimeDelegate() {
        RuntimeDelegate.setInstance(new StubRuntimeDelegate());
    }

    @Test
    void productoRestEndpointsDevuelvenCodigosHttpAdecuados() {
        Producto p = Producto.builder()
                .id(1L).codigo("CAF-001").nombre("Espresso").descripcion("Intenso")
                .categoria(CategoriaProducto.BEBIDA_CALIENTE).precio(new BigDecimal("45.00"))
                .stock(10).disponible(true).build();

        when(productoService.listarTodos()).thenReturn(List.of(p));
        when(productoService.listarDisponibles()).thenReturn(List.of(p));
        when(productoService.listarPorCategoria(CategoriaProducto.BEBIDA_CALIENTE)).thenReturn(List.of(p));
        when(productoService.buscarPorId(1L)).thenReturn(p);
        when(productoService.crear(any(), any(), any(), any(), any(), any(), any())).thenReturn(p);
        when(productoService.actualizar(any(), any(), any(), any(), any(), any(), any(), any())).thenReturn(p);

        assertEquals(200, productoResource.listar(null, null).getStatus());
        assertEquals(200, productoResource.listar(null, true).getStatus());
        assertEquals(200, productoResource.listar("BEBIDA_CALIENTE", false).getStatus());
        assertThrows(BusinessException.class, () -> productoResource.listar("INVALIDA", false));

        assertEquals(200, productoResource.obtenerPorId(1L).getStatus());

        ProductoDTO dto = ProductoDTO.from(p);
        assertEquals(201, productoResource.crear(dto).getStatus());
        assertThrows(BusinessException.class, () -> productoResource.crear(null));

        assertEquals(200, productoResource.actualizar(1L, dto).getStatus());
        assertThrows(BusinessException.class, () -> productoResource.actualizar(1L, null));

        assertEquals(204, productoResource.eliminar(1L).getStatus());
        verify(productoService).eliminar(1L);
    }

    @Test
    void pedidoRestEndpointsDevuelvenJsonYCodigosCorrectos() {
        Producto prod = Producto.builder().id(1L).codigo("CAF-001").nombre("Espresso").build();
        DetallePedido det = DetallePedido.builder().producto(prod).cantidad(1).precioUnitario(new BigDecimal("45.00"))
                .subtotalLinea(new BigDecimal("45.00")).build();
        Pedido pedido = Pedido.builder()
                .id(10L).folio("CAF-2026-1001")
                .cliente(Cliente.builder().id(2L).nombre("Lucía").build())
                .empleado(Empleado.builder().id(1L).nombre("Ana").build())
                .fechaPedido(LocalDateTime.now())
                .estado(EstadoPedido.PENDIENTE).tipoPromocion("NINGUNA")
                .subtotal(new BigDecimal("45.00")).descuento(BigDecimal.ZERO)
                .impuesto(new BigDecimal("7.20")).total(new BigDecimal("52.20"))
                .detalles(List.of(det)).build();

        when(pedidoService.listarTodos()).thenReturn(List.of(pedido));
        when(pedidoService.buscarPorId(10L)).thenReturn(pedido);
        when(pedidoService.registrarPedido(any(), any(), any(), any())).thenReturn(pedido);
        when(pedidoService.actualizarEstado(10L, EstadoPedido.COMPLETADO)).thenReturn(pedido);
        when(pedidoService.cancelarPedido(10L)).thenReturn(pedido);

        assertEquals(200, pedidoResource.listar().getStatus());
        Response rGet = pedidoResource.obtenerPorId(10L);
        assertEquals(200, rGet.getStatus());
        assertEquals("CAF-2026-1001", ((PedidoDTO) rGet.getEntity()).getFolio());

        CrearPedidoRequest req = CrearPedidoRequest.builder()
                .empleadoId(1L).clienteId(2L).codigoPromocion("AUTO")
                .items(List.of(ItemPedidoRequest.builder().productoId(1L).cantidad(1).build()))
                .build();
        assertEquals(201, pedidoResource.crear(req).getStatus());
        assertThrows(BusinessException.class, () -> pedidoResource.crear(null));

        assertEquals(200, pedidoResource.actualizarEstado(10L, new EstadoPedidoRequest(EstadoPedido.COMPLETADO)).getStatus());
        assertThrows(BusinessException.class, () -> pedidoResource.actualizarEstado(10L, null));
        assertThrows(BusinessException.class, () -> pedidoResource.actualizarEstado(10L, new EstadoPedidoRequest(null)));

        assertEquals(200, pedidoResource.cancelar(10L).getStatus());
    }

    @Test
    void corsFilterYBusinessExceptionMapperFuncionan() {
        CorsFilter filter = new CorsFilter();
        ContainerRequestContext reqOptions = mock(ContainerRequestContext.class);
        when(reqOptions.getMethod()).thenReturn("OPTIONS");
        filter.filter(reqOptions);
        verify(reqOptions).abortWith(any(Response.class));

        ContainerRequestContext reqGet = mock(ContainerRequestContext.class);
        when(reqGet.getMethod()).thenReturn("GET");
        filter.filter(reqGet);
        verify(reqGet, never()).abortWith(any());

        ContainerResponseContext resCtx = mock(ContainerResponseContext.class);
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        when(resCtx.getHeaders()).thenReturn(headers);
        filter.filter(reqGet, resCtx);
        assertEquals("*", headers.getFirst("Access-Control-Allow-Origin"));

        BusinessExceptionMapper mapper = new BusinessExceptionMapper();
        Response errRes = mapper.toResponse(new BusinessException("No encontrado", 404));
        assertEquals(404, errRes.getStatus());
        ApiError body = (ApiError) errRes.getEntity();
        assertEquals("No encontrado", body.getMessage());

        Response unknownCode = mapper.toResponse(new BusinessException("Custom", 499));
        assertEquals(499, unknownCode.getStatus());
    }

    /**
     * Implementación mínima de RuntimeDelegate para pruebas unitarias JAX-RS fuera del contenedor Payara.
     */
    private static final class StubRuntimeDelegate extends RuntimeDelegate {
        @Override
        public Response.ResponseBuilder createResponseBuilder() {
            return new StubResponseBuilder();
        }

        @Override public UriBuilder createUriBuilder() { return null; }
        @Override public Variant.VariantListBuilder createVariantListBuilder() { return null; }
        @Override public <T> T createEndpoint(Application application, Class<T> endpointType) { return null; }
        @Override public <T> HeaderDelegate<T> createHeaderDelegate(Class<T> type) { return null; }
        @Override public Link.Builder createLinkBuilder() { return null; }
        @Override public jakarta.ws.rs.SeBootstrap.Configuration.Builder createConfigurationBuilder() { return null; }
        @Override public CompletionStage<jakarta.ws.rs.SeBootstrap.Instance> bootstrap(Application app, jakarta.ws.rs.SeBootstrap.Configuration cfg) { return null; }
        @Override public CompletionStage<jakarta.ws.rs.SeBootstrap.Instance> bootstrap(Class<? extends Application> clazz, jakarta.ws.rs.SeBootstrap.Configuration cfg) { return null; }
        @Override public jakarta.ws.rs.core.EntityPart.Builder createEntityPartBuilder(String partName) { return null; }
    }

    private static final class StubResponseBuilder extends Response.ResponseBuilder {
        private int status = 200;
        private Object entity;
        private MediaType mediaType;

        @Override public Response build() { return new StubResponse(status, entity, mediaType); }
        @Override public Response.ResponseBuilder clone() { return this; }
        @Override public Response.ResponseBuilder status(int status) { this.status = status; return this; }
        @Override public Response.ResponseBuilder status(int status, String reasonPhrase) { this.status = status; return this; }
        @Override public Response.ResponseBuilder entity(Object entity) { this.entity = entity; return this; }
        @Override public Response.ResponseBuilder entity(Object entity, Annotation[] annotations) { this.entity = entity; return this; }
        @Override public Response.ResponseBuilder type(MediaType type) { this.mediaType = type; return this; }
        @Override
        public Response.ResponseBuilder type(String type) {
            if (type != null && type.contains("/")) {
                String[] parts = type.split("/", 2);
                this.mediaType = new MediaType(parts[0], parts[1]);
            }
            return this;
        }
        @Override public Response.ResponseBuilder allow(String... methods) { return this; }
        @Override public Response.ResponseBuilder allow(Set<String> methods) { return this; }
        @Override public Response.ResponseBuilder cacheControl(CacheControl cacheControl) { return this; }
        @Override public Response.ResponseBuilder encoding(String encoding) { return this; }
        @Override public Response.ResponseBuilder header(String name, Object value) { return this; }
        @Override public Response.ResponseBuilder replaceAll(MultivaluedMap<String, Object> headers) { return this; }
        @Override public Response.ResponseBuilder language(String language) { return this; }
        @Override public Response.ResponseBuilder language(Locale language) { return this; }
        @Override public Response.ResponseBuilder variant(Variant variant) { return this; }
        @Override public Response.ResponseBuilder contentLocation(URI location) { return this; }
        @Override public Response.ResponseBuilder cookie(NewCookie... cookies) { return this; }
        @Override public Response.ResponseBuilder expires(Date expires) { return this; }
        @Override public Response.ResponseBuilder lastModified(Date lastModified) { return this; }
        @Override public Response.ResponseBuilder location(URI location) { return this; }
        @Override public Response.ResponseBuilder tag(EntityTag tag) { return this; }
        @Override public Response.ResponseBuilder tag(String tag) { return this; }
        @Override public Response.ResponseBuilder variants(Variant... variants) { return this; }
        @Override public Response.ResponseBuilder variants(List<Variant> variants) { return this; }
        @Override public Response.ResponseBuilder links(Link... links) { return this; }
        @Override public Response.ResponseBuilder link(URI uri, String rel) { return this; }
        @Override public Response.ResponseBuilder link(String uri, String rel) { return this; }
    }

    private static final class StubResponse extends Response {
        private final int status;
        private final Object entity;
        private final MediaType mediaType;

        StubResponse(int status, Object entity, MediaType mediaType) {
            this.status = status;
            this.entity = entity;
            this.mediaType = mediaType;
        }

        @Override public int getStatus() { return status; }
        @Override public StatusType getStatusInfo() { return Status.fromStatusCode(status); }
        @Override public Object getEntity() { return entity; }
        @Override public boolean hasEntity() { return entity != null; }
        @Override public MediaType getMediaType() { return mediaType; }
        @Override public <T> T readEntity(Class<T> entityType) { return entityType.cast(entity); }
        @Override public <T> T readEntity(GenericType<T> entityType) { return null; }
        @Override public <T> T readEntity(Class<T> entityType, Annotation[] annotations) { return entityType.cast(entity); }
        @Override public <T> T readEntity(GenericType<T> entityType, Annotation[] annotations) { return null; }
        @Override public boolean bufferEntity() { return false; }
        @Override public void close() { /* no-op */ }
        @Override public Locale getLanguage() { return null; }
        @Override public int getLength() { return -1; }
        @Override public Set<String> getAllowedMethods() { return Set.of(); }
        @Override public Map<String, NewCookie> getCookies() { return Map.of(); }
        @Override public EntityTag getEntityTag() { return null; }
        @Override public Date getDate() { return null; }
        @Override public Date getLastModified() { return null; }
        @Override public URI getLocation() { return null; }
        @Override public Set<Link> getLinks() { return Set.of(); }
        @Override public boolean hasLink(String relation) { return false; }
        @Override public Link getLink(String relation) { return null; }
        @Override public Link.Builder getLinkBuilder(String relation) { return null; }
        @Override public MultivaluedMap<String, Object> getMetadata() { return new MultivaluedHashMap<>(); }
        @Override public MultivaluedMap<String, String> getStringHeaders() { return new MultivaluedHashMap<>(); }
        @Override public String getHeaderString(String name) { return null; }
    }
}
