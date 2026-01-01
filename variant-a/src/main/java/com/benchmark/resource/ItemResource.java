package com.benchmark.resource;

import com.benchmark.dao.CategoryDAO;
import com.benchmark.dao.ItemDAO;
import com.benchmark.dto.ItemDTO;
import com.benchmark.dto.PageResponse;
import com.benchmark.entity.Category;
import com.benchmark.entity.Item;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.stream.Collectors;

@Path("/items")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ItemResource {

    private final ItemDAO itemDAO;
    private final CategoryDAO categoryDAO;

    public ItemResource() {
        this.itemDAO = new ItemDAO();
        this.categoryDAO = new CategoryDAO();
    }

    @GET
    public Response getAllItems(
            @QueryParam("categoryId") Long categoryId,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size) {
        List<Item> items;
        long total;
        
        if (categoryId != null) {
            items = itemDAO.findByCategoryId(categoryId, page, size);
            total = itemDAO.countByCategoryId(categoryId);
        } else {
            items = itemDAO.findAll(page, size);
            total = itemDAO.count();
        }
        
        List<ItemDTO> dtos = items.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
        PageResponse<ItemDTO> response = new PageResponse<>(dtos, page, size, total);
        return Response.ok(response).build();
    }

    @GET
    @Path("/{id}")
    public Response getItemById(@PathParam("id") Long id) {
        return itemDAO.findById(id)
                .map(this::toDTO)
                .map(dto -> Response.ok(dto).build())
                .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }

    @POST
    public Response createItem(ItemDTO dto) {
        Category category = categoryDAO.findById(dto.getCategoryId())
                .orElseThrow(() -> new NotFoundException("Category not found"));
        
        Item item = new Item();
        item.setSku(dto.getSku());
        item.setName(dto.getName());
        item.setPrice(dto.getPrice());
        item.setStock(dto.getStock());
        item.setCategory(category);
        
        Item saved = itemDAO.save(item);
        return Response.status(Response.Status.CREATED).entity(toDTO(saved)).build();
    }

    @PUT
    @Path("/{id}")
    public Response updateItem(@PathParam("id") Long id, ItemDTO dto) {
        return itemDAO.findById(id)
                .map(existing -> {
                    existing.setSku(dto.getSku());
                    existing.setName(dto.getName());
                    existing.setPrice(dto.getPrice());
                    existing.setStock(dto.getStock());
                    if (dto.getCategoryId() != null && !dto.getCategoryId().equals(existing.getCategory().getId())) {
                        Category category = categoryDAO.findById(dto.getCategoryId())
                                .orElseThrow(() -> new NotFoundException("Category not found"));
                        existing.setCategory(category);
                    }
                    return itemDAO.update(id, existing);
                })
                .flatMap(updated -> updated)
                .map(this::toDTO)
                .map(updated -> Response.ok(updated).build())
                .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }

    @DELETE
    @Path("/{id}")
    public Response deleteItem(@PathParam("id") Long id) {
        if (itemDAO.delete(id)) {
            return Response.noContent().build();
        }
        return Response.status(Response.Status.NOT_FOUND).build();
    }

    private ItemDTO toDTO(Item item) {
        return new ItemDTO(
                item.getId(),
                item.getSku(),
                item.getName(),
                item.getPrice(),
                item.getStock(),
                item.getCategory().getId(),
                item.getUpdatedAt()
        );
    }
}

