package me.truong.controller;

import lombok.RequiredArgsConstructor;
import me.truong.entity.Category;
import me.truong.services.ICategoryService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.Optional;

@Controller
@RequiredArgsConstructor
public class CategoryGraphQLController {

    private final ICategoryService categoryService;

    @QueryMapping
    public List<Category> categories(@Argument Integer page, @Argument Integer size, @Argument String name) {
        Pageable pageable = PageRequest.of(page != null ? page : 0, size != null ? size : 10);
        if (name != null && !name.isEmpty()) {
            return categoryService.findByCategoryNameContaining(name, pageable).getContent();
        }
        return categoryService.findAll(pageable).getContent();
    }

    @QueryMapping
    public Category category(@Argument Long id) {
        return categoryService.findById(id).orElse(null);
    }

    @MutationMapping
    public Category addCategory(@Argument String categoryName,
                                @Argument String iconFilename,
                                @Argument Integer status) {
        Category cat = new Category();
        cat.setCategoryName(categoryName);
        cat.setIcon(iconFilename);
        cat.setStatus(status);
        return categoryService.save(cat);
    }

    @MutationMapping
    public Category updateCategory(@Argument Long id,
                                   @Argument String categoryName,
                                   @Argument String iconFilename,
                                   @Argument Integer status) {
        Category cat = categoryService.findById(id).orElseThrow(() -> new RuntimeException("Category not found"));
        cat.setCategoryName(categoryName);
        if (iconFilename != null && !iconFilename.isEmpty()) {
            cat.setIcon(iconFilename);
        }
        cat.setStatus(status);
        return categoryService.save(cat);
    }

    @MutationMapping
    public Boolean deleteCategory(@Argument Long id) {
        Optional<Category> opt = categoryService.findById(id);
        if (opt.isEmpty()) return false;
        categoryService.delete(opt.get());
        return true;
    }
}