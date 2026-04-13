package com.example.quarkus.resource;


import com.example.quarkus.dto.ProductUpdate;
import com.example.quarkus.entity.Product;
import com.example.quarkus.enums.Category;
import com.example.quarkus.service.ProductService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.enums.SecuritySchemeType;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.security.SecurityScheme;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.net.URI;
import java.util.List;

//equivalent to @requestmapping
@Path("/api/product")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Product", description = "API to manage product catalog")
@SecurityScheme(
        securitySchemeName = "basicAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "basic"
)
public class ProductResource {

    @Inject
    ProductService service;


    @GET
    @Operation(summary = "List all products by different ways")
    @APIResponse(responseCode = "200", description = "List of all products")
    public List<Product> findAll(
            @QueryParam("category") Category category,
            @QueryParam("inStock") Boolean inStock,
            @QueryParam("q") String search
    ) {
        if (search != null && !search.isBlank()) return service.search(search);
        if (inStock != null && inStock) return service.listerInStock();
        if (category != null) return service.listByCategory(category);
        return service.findAll();
    }

    //equivalent to @getmapping
    @GET
    @Path("/{id}")
    @Operation(summary = "Fetch product by id")
    @APIResponse(responseCode = "200", description = "Product found")
    @APIResponse(responseCode = "404", description = "Product not found")
    public Product findById(@PathParam("id") Long id) {
        return service.findById(id);
    }

    //equivalent to @postmapping
    @POST
    @RolesAllowed("ADMIN")
    @Operation(summary = "Create new product")
    //we return a response to add specific code return and to add in header the link to the resource
    @APIResponse(responseCode = "201", description = "Product created",
            content = @Content(schema = @Schema(implementation = Product.class)))
    @APIResponse(responseCode = "400", description = "Invalid data")
    public Response createProduct(@Valid Product req) {
        Product created = service.create(req);
        return Response.created(URI.create("/api/product/" + created.id))
                .entity(created)
                .build();
    }

    //equivalent to @patchmapping
    @PATCH
    @Path("/{id}")
    @RolesAllowed({"ADMIN", "USER"})
    @Operation(summary = "Update a product")
    @APIResponse(responseCode = "200", description = "Product updated")
    @APIResponse(responseCode = "404", description = "Product not found")
    public Product update(@PathParam("id") Long id, @Valid ProductUpdate dto) {
        return service.update(id, dto);
    }

    //equivalent to @deletemapping
    @DELETE
    @Path("/{id}")
    @RolesAllowed("ADMIN")
    @Operation(summary = "delete")
    //we return a response to add specific code return without body
    @APIResponse(responseCode = "204", description = "Product deleted")
    @APIResponse(responseCode = "404", description = "Product not found")
    public Response delete(@PathParam("id") Long id) {
        service.delete(id);
        return Response.noContent().build();
    }
}