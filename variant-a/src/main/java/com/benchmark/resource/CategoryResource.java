package com.benchmark.resource;

import com.benchmark.dao.CategoryDAO;
import com.benchmark.dao.ItemDAO;
import com.benchmark.dto.CategoryDTO;
import com.benchmark.dto.ItemDTO;
import com.benchmark.dto.PageResponse;
import com.benchmark.entity.Category;
import com.benchmark.entity.Item;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.stream.Collectors;

@Path("/categories")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CategoryResource {

    private final CategoryDAO categoryDAO;
    private final ItemDAO itemDAO;

    public CategoryResource() {
        this.categoryDAO = new CategoryDAO();
        this.itemDAO = new ItemDAO();
    }

    @GET
    public Response getAllCategories(
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size) {
        List<Category> categories = categoryDAO.findAll(page, size);
        long total = categoryDAO.count();
        List<CategoryDTO> dtos = categories.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
        PageResponse<CategoryDTO> response = new PageResponse<>(dtos, page, size, total);
        return Response.ok(response).build();
    }

    @GET
    @Path("/{id}")
    public Response getCategoryById(@PathParam("id") Long id) {
        return categoryDAO.findById(id)
                .map(this::toDTO)
                .map(dto -> Response.ok(dto).build())
                .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }

    @POST
    public Response createCategory(CategoryDTO dto) {
        Category category = new Category();
        category.setCode(dto.getCode());
        category.setName(dto.getName());
        Category saved = categoryDAO.save(category);
        return Response.status(Response.Status.CREATED).entity(toDTO(saved)).build();
    }

    @PUT
    @Path("/{id}")
    public Response updateCategory(@PathParam("id") Long id, CategoryDTO dto) {
        Category category = new Category();
        category.setCode(dto.getCode());
        category.setName(dto.getName());
        return categoryDAO.update(id, category)
                .map(this::toDTO)
                .map(updated -> Response.ok(updated).build())
                .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }

    @DELETE
    @Path("/{id}")
    public Response deleteCategory(@PathParam("id") Long id) {
        if (categoryDAO.delete(id)) {
            return Response.noContent().build();
        }
        return Response.status(Response.Status.NOT_FOUND).build();
    }

    @GET
    @Path("/{id}/items")
    public Response getCategoryItems(
            @PathParam("id") Long id,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size) {
        if (!categoryDAO.findById(id).isPresent()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        List<Item> items = itemDAO.findByCategoryId(id, page, size);
        long total = itemDAO.countByCategoryId(id);
        List<ItemDTO> dtos = items.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
        PageResponse<ItemDTO> response = new PageResponse<>(dtos, page, size, total);
        return Response.ok(response).build();
    }

    private CategoryDTO toDTO(Category category) {
        return new CategoryDTO(
                category.getId(),
                category.getCode(),
                category.getName(),
                category.getUpdatedAt()
        );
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

