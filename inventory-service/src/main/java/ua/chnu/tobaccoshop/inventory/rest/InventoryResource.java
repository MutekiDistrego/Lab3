package ua.chnu.tobaccoshop.inventory.rest;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import ua.chnu.tobaccoshop.inventory.model.InventoryItem;
import ua.chnu.tobaccoshop.inventory.repository.InventoryRepository;

import java.util.List;
import java.util.Map;

@Path("/api/inventory")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class InventoryResource {

    @Inject
    InventoryRepository inventoryRepository;

    @GET
    public List<InventoryItem> getAllInventory() {
        return inventoryRepository.findAll();
    }

    @GET
    @Path("/{productId}")
    public Response getInventoryByProductId(@PathParam("productId") Long productId) {
        return inventoryRepository.findByProductId(productId)
                .map(item -> Response.ok(item).build())
                .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }

    @GET
    @Path("/check/{productId}/{quantity}")
    public Response checkAvailability(@PathParam("productId") Long productId,
                                      @PathParam("quantity") Integer quantity) {
        boolean available = inventoryRepository.checkAvailability(productId, quantity);
        return Response.ok(Map.of("available", available)).build();
    }

    @POST
    @Path("/reserve/{productId}/{quantity}")
    public Response reserveStock(@PathParam("productId") Long productId,
                                 @PathParam("quantity") Integer quantity) {
        boolean reserved = inventoryRepository.reserveStock(productId, quantity);
        if (reserved) {
            return Response.ok(Map.of("reserved", true)).build();
        }
        return Response.status(Response.Status.CONFLICT)
                .entity(Map.of("reserved", false, "message", "Insufficient stock"))
                .build();
    }

    @POST
    @Path("/release/{productId}/{quantity}")
    public Response releaseStock(@PathParam("productId") Long productId,
                                 @PathParam("quantity") Integer quantity) {
        boolean released = inventoryRepository.releaseStock(productId, quantity);
        return Response.ok(Map.of("released", released)).build();
    }

    @PUT
    @Path("/{productId}/{quantity}")
    public Response updateStock(@PathParam("productId") Long productId,
                                @PathParam("quantity") Integer quantity) {
        inventoryRepository.updateStock(productId, quantity);
        return Response.ok().build();
    }
}