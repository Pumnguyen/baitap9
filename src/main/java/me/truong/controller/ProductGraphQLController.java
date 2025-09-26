package me.truong.controller;

import lombok.RequiredArgsConstructor;
import me.truong.entity.Product;
import me.truong.entity.Category;
import me.truong.model.Response;
import me.truong.services.IProductService;
import me.truong.services.ICategoryService;
import me.truong.services.IStorageService;
import org.springframework.data.domain.*;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import org.springframework.web.multipart.MultipartFile;

import java.util.Date;
import java.util.Optional;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class ProductGraphQLController {

    private final IProductService productService;
    private final ICategoryService categoryService;
    private final IStorageService storageService;

    /**
     * Lấy danh sách sản phẩm có phân trang + sắp xếp + lọc category.
     * query ví dụ:
     * {
     *   products(page:0,size:10,sortField:"productId",direction:"desc",categoryId:1){
     *     success
     *     message
     *     data { content { productId productName } totalElements }
     *   }
     * }
     */
    @QueryMapping
    public Response products(@Argument Integer page,
                             @Argument Integer size,
                             @Argument String sortField,
                             @Argument String direction,
                             @Argument Long categoryId) {

        int p = page != null ? page : 0;
        int s = size != null ? size : 10;
        String field = (sortField != null && !sortField.isEmpty()) ? sortField : "productId";
        Sort.Direction dir = (direction != null && direction.equalsIgnoreCase("desc"))
                ? Sort.Direction.DESC : Sort.Direction.ASC;

        Pageable pageable = PageRequest.of(p, s, Sort.by(dir, field));

        Page<Product> result;
        if (categoryId != null) {
            result = productService.findByCategoryId(categoryId, pageable);
        } else {
            result = productService.findAll(pageable);
        }

        return new Response(true, "Thành công", result);
    }

    @QueryMapping
    public Response product(@Argument Long id) {
        return productService.findById(id)
                .<Response>map(p -> new Response(true, "Thành công", p))
                .orElseGet(() -> new Response(false, "Không tìm thấy sản phẩm", null));
    }

    /**
     * Thêm sản phẩm mới (hỗ trợ upload ảnh).
     * Client phải gửi mutation multipart theo graphql-multipart-request-spec.
     */
    @MutationMapping
    public Product addProduct(@Argument String productName,
                              @Argument int quantity,
                              @Argument double unitPrice,
                              @Argument String description,
                              @Argument double discount,
                              @Argument int status,
                              @Argument Long categoryId,
                              @Argument String imagesFilename) {
    	System.out.println("run product");
        Product product = new Product();
        product.setProductName(productName);
        product.setQuantity(quantity);
        product.setUnitPrice(unitPrice);
        product.setDescription(description);
        product.setDiscount(discount);
        product.setStatus((short)status);
        product.setCreateDate(new Date());
        product.setImages(imagesFilename);
        
        Category category = categoryService.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category not found"));
        product.setCategory(category);
        System.out.println("save product"+imagesFilename);
        return productService.save(product);
    }

    @MutationMapping
    public Product updateProduct(@Argument Long id,
                                 @Argument String productName,
                                 @Argument int quantity,
                                 @Argument double unitPrice,
                                 @Argument String description,
                                 @Argument double discount,
                                 @Argument int status,
                                 @Argument Long categoryId,
                                 @Argument String imagesFilename) {

        Product product = productService.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        product.setProductName(productName);
        product.setQuantity(quantity);
        product.setUnitPrice(unitPrice);
        product.setDescription(description);
        product.setDiscount(discount);
        product.setStatus((short)status);
        product.setImages(imagesFilename);

        Category category = categoryService.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category not found"));
        product.setCategory(category);

        return productService.save(product);
    }

    @MutationMapping
    public Boolean deleteProduct(@Argument Long id) {
        Optional<Product> opt = productService.findById(id);
        if (opt.isEmpty()) {
            return false;
        }
        productService.delete(opt.get());
        return true;
    }
    
//    @MutationMapping
//    public Boolean deleteProduct(@Argument Long id) {
//        Optional<Category> opt = categoryService.findById(id);
//        if (opt.isEmpty()) return false;
//        categoryService.delete(opt.get());
//        return true;
//    }
}
