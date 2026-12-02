package iuh.wwwprogramming.controller;

import iuh.wwwprogramming.dto.ProductCreateDTO;
import iuh.wwwprogramming.dto.ProductResponseDTO;
import iuh.wwwprogramming.dto.ProductUpdateDTO;
import iuh.wwwprogramming.service.CategoryService;
import iuh.wwwprogramming.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

@Controller
@RequestMapping("/admin/products")
@RequiredArgsConstructor
public class AdminProductController {

    private static final Set<String> ALLOWED_IMAGE_EXTENSIONS = Set.of(".jpg", ".jpeg", ".png", ".webp", ".gif");

    @ModelAttribute("activeMenu")
    public String activeMenu() {
        return "products";
    }

    private final ProductService productService;
    private final CategoryService categoryService;

    @GetMapping
    public String listProducts(
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "categoryId", required = false) String categoryId,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            Model model) {

        int pageIndex = Math.max(0, page);
        int pageSize = (size == 10 || size == 20 || size == 50) ? size : 10;

        Pageable pageable = PageRequest.of(pageIndex, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<ProductResponseDTO> productPage = productService.getProducts(keyword, categoryId, pageable);

        model.addAttribute("products", productPage);
        model.addAttribute("categories", categoryService.getActiveCategories());
        model.addAttribute("keyword", keyword != null ? keyword.trim() : "");
        model.addAttribute("categoryId", categoryId != null ? categoryId.trim() : "");
        model.addAttribute("currentPage", pageIndex);
        model.addAttribute("pageSize", pageSize);

        return "admin/product-list";
    }

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        if (!model.containsAttribute("productDTO")) {
            ProductCreateDTO dto = new ProductCreateDTO();
            dto.setProductCode(productService.generateNextProductCode());
            model.addAttribute("productDTO", dto);
        } else if (model.getAttribute("productDTO") instanceof ProductCreateDTO dto
                && (dto.getProductCode() == null || dto.getProductCode().isBlank())) {
            dto.setProductCode(productService.generateNextProductCode());
        }
        model.addAttribute("categories", categoryService.getActiveCategories());
        return "admin/product-create";
    }

    @PostMapping("/create")
    public String createProduct(
            @Valid @ModelAttribute("productDTO") ProductCreateDTO productDTO,
            BindingResult bindingResult,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
            RedirectAttributes redirectAttributes,
            Model model) {

        String imageExt = validateAndResolveImageExtension(imageFile, bindingResult);

        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", categoryService.getActiveCategories());
            return "admin/product-create";
        }

        return executeSaveWithOptionalImage(
                imageFile,
                imageExt,
                productDTO::setImageUrl,
                productDTO.getImageUrl(),
                () -> productService.createProduct(productDTO),
                redirectAttributes,
                "Thêm mới sản phẩm mỹ phẩm thành công!",
                "admin/product-create",
                model
        );
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") String id, Model model, RedirectAttributes redirectAttributes) {
        try {
            if (!model.containsAttribute("productDTO")) {
                ProductUpdateDTO productDTO = productService.getProductForEdit(id);
                model.addAttribute("productDTO", productDTO);
            }
            model.addAttribute("categories", categoryService.getActiveCategories());
            return "admin/product-edit";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/admin/products";
        }
    }

    @PostMapping("/edit/{id}")
    public String updateProduct(
            @PathVariable("id") String id,
            @Valid @ModelAttribute("productDTO") ProductUpdateDTO productDTO,
            BindingResult bindingResult,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (productDTO.getId() == null || productDTO.getId().isBlank()) {
            productDTO.setId(id);
        }

        String imageExt = validateAndResolveImageExtension(imageFile, bindingResult);

        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", categoryService.getActiveCategories());
            return "admin/product-edit";
        }

        return executeSaveWithOptionalImage(
                imageFile,
                imageExt,
                productDTO::setImageUrl,
                productDTO.getImageUrl(),
                () -> productService.updateProduct(id, productDTO),
                redirectAttributes,
                "Cập nhật sản phẩm mỹ phẩm thành công!",
                "admin/product-edit",
                model
        );
    }

    private String executeSaveWithOptionalImage(
            MultipartFile imageFile,
            String imageExt,
            Consumer<String> imageUrlSetter,
            String previousImageUrl,
            Runnable saveAction,
            RedirectAttributes redirectAttributes,
            String successMessage,
            String formView,
            Model model) {

        Path savedImagePath = null;
        try {
            if (imageExt != null) {
                savedImagePath = saveProductImageFile(imageFile, imageExt);
                imageUrlSetter.accept("/uploads/products/" + savedImagePath.getFileName());
            }
            saveAction.run();
            redirectAttributes.addFlashAttribute("successMessage", successMessage);
            return "redirect:/admin/products";
        } catch (IOException e) {
            deleteSilently(savedImagePath);
            imageUrlSetter.accept(previousImageUrl);
            model.addAttribute("categories", categoryService.getActiveCategories());
            model.addAttribute("errorMessage", "Không thể tải lên hình ảnh sản phẩm. Vui lòng thử lại!");
            return formView;
        } catch (IllegalArgumentException e) {
            deleteSilently(savedImagePath);
            imageUrlSetter.accept(previousImageUrl);
            model.addAttribute("categories", categoryService.getActiveCategories());
            model.addAttribute("errorMessage", e.getMessage());
            return formView;
        }
    }

    private String validateAndResolveImageExtension(MultipartFile imageFile, BindingResult bindingResult) {
        if (imageFile == null || imageFile.isEmpty()) {
            return null;
        }

        String ext = extractImageExtension(imageFile.getOriginalFilename());
        if (ext == null || !ALLOWED_IMAGE_EXTENSIONS.contains(ext)) {
            bindingResult.rejectValue("imageUrl", "error.imageFile",
                    "Chỉ chấp nhận file ảnh có định dạng .jpg, .jpeg, .png, .webp hoặc .gif!");
            return null;
        }
        return ext;
    }

    private String extractImageExtension(String originalFilename) {
        if (originalFilename == null) {
            return null;
        }
        String cleanName = StringUtils.cleanPath(originalFilename);
        int dotIndex = cleanName.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == cleanName.length() - 1) {
            return null;
        }
        return cleanName.substring(dotIndex).toLowerCase(Locale.ROOT);
    }

    private Path saveProductImageFile(MultipartFile imageFile, String ext) throws IOException {
        Path uploadDir = Paths.get("uploads", "products").toAbsolutePath().normalize();
        Files.createDirectories(uploadDir);

        String filename = UUID.randomUUID() + ext;
        Path targetPath = uploadDir.resolve(filename);
        try (InputStream inputStream = imageFile.getInputStream()) {
            Files.copy(inputStream, targetPath, StandardCopyOption.REPLACE_EXISTING);
        }
        return targetPath;
    }

    private void deleteSilently(Path path) {
        if (path != null) {
            try {
                Files.deleteIfExists(path);
            } catch (IOException ignored) {
                // Best-effort cleanup if saving to DB fails
            }
        }
    }

    @PostMapping("/delete/{id}")
    public String deleteProduct(
            @PathVariable("id") String id,
            RedirectAttributes redirectAttributes) {
        try {
            productService.deleteProduct(id);
            redirectAttributes.addFlashAttribute("successMessage", "Xóa sản phẩm mỹ phẩm thành công!");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể xóa sản phẩm vào lúc này. Vui lòng thử lại sau!");
        }
        return "redirect:/admin/products";
    }
}
