package vn.iotstar.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import jakarta.validation.Valid;
import vn.iotstar.entity.CategoryEntity;
import vn.iotstar.model.CategoryModel;
import vn.iotstar.service.ICategoryService;

@Controller
@RequestMapping("admin/categories")
public class CategoryController {

	@Autowired
	ICategoryService categoryService;

	@GetMapping("add")
	public String add(ModelMap model) {
		CategoryModel cateModel = new CategoryModel();
		cateModel.setIsEdit(false);
		model.addAttribute("category", cateModel);
		return "admin/categories/addOrEdit";
	}

	@PostMapping("saveOrUpdate")
	public ModelAndView saveOrUpdate(ModelMap model,
	        @Valid @ModelAttribute("category") CategoryModel cateMdel,
	        BindingResult result,
	        @RequestParam("imageFile") MultipartFile imageFile) {

	    if (result.hasErrors()) {
	        return new ModelAndView("admin/categories/addOrEdit");
	    }

	    CategoryEntity entity = new CategoryEntity();
	    BeanUtils.copyProperties(cateMdel, entity);

	    try {
	        // Nếu người dùng upload ảnh mới
	        if (imageFile != null && !imageFile.isEmpty()) {
	            String fileName = StringUtils.cleanPath(imageFile.getOriginalFilename());

	            // Đường dẫn thư mục lưu ảnh
	            String uploadDir = "src/main/resources/static/uploads/";
	            Path uploadPath = Paths.get(uploadDir);

	            if (!Files.exists(uploadPath)) {
	                Files.createDirectories(uploadPath);
	            }

	            Files.copy(imageFile.getInputStream(),
	                       uploadPath.resolve(fileName),
	                       StandardCopyOption.REPLACE_EXISTING);

	            entity.setImages(fileName); // chỉ lưu tên file
	        } else {
	            // Nếu là update mà không chọn ảnh mới → giữ ảnh cũ
	            if (cateMdel.getCategoryId() != null) {
	                Optional<CategoryEntity> oldEntity = categoryService.findById(cateMdel.getCategoryId());
	                if (oldEntity.isPresent()) {
	                    entity.setImages(oldEntity.get().getImages());
	                }
	            }
	        }
	    } catch (IOException e) {
	        e.printStackTrace();
	    }

	    categoryService.save(entity);

//	    String message = cateMdel.getIsEdit() ? "Category is Edited!!!!!!!" : "Category is saved!!!!!!!";
//	    model.addAttribute("message", message);

	    return new ModelAndView("forward:/admin/categories", model);
	}


	@RequestMapping("")
	public String list(ModelMap model) {
		List<CategoryEntity> list = categoryService.findAll();
		model.addAttribute("categories", list);
		return "admin/categories/list";
	}

	@GetMapping("delete/{categoryId}")
	public ModelAndView delete(ModelMap model, @PathVariable("categoryId") Long categoryId) {
		categoryService.deleteById(categoryId);
		model.addAttribute("message", "Category is deleted!!!!");
		return new ModelAndView("forward:/admin/categories", model);
	}

	@GetMapping("search")
	public String search(ModelMap model, @RequestParam(name = "categoryName", required = false) String categoryName) {
		List<CategoryEntity> list;
		if (StringUtils.hasText(categoryName)) {
			list = categoryService.findByCategoryNameContaining(categoryName);
		} else {
			list = categoryService.findAll();
		}
		model.addAttribute("categories", list);
		return "admin/categories/search";
	}

	@RequestMapping("searchpaginated")
	public String search(ModelMap model, @RequestParam(name = "categoryName", required = false) String categoryName,
			@RequestParam(name = "page", required = false) Optional<Integer> page,
			@RequestParam(name = "size", required = false) Optional<Integer> size) {

		int currentPage = page.orElse(1);
		int pageSize = size.orElse(3);

		Pageable pageable = PageRequest.of(currentPage - 1, pageSize, Sort.by("categoryName"));
		Page<CategoryEntity> resultPage;

		if (StringUtils.hasText(categoryName)) {
			resultPage = categoryService.findByCategoryNameContaining(categoryName, pageable);
			model.addAttribute("categoryName", categoryName);
		} else {
			resultPage = categoryService.findAll(pageable);
		}

		int totalPages = resultPage.getTotalPages();
		if (totalPages > 0) {
			int buttonsToShow = 5;
			int start = Math.max(1, currentPage - buttonsToShow / 2);
			int end = Math.min(totalPages, start + buttonsToShow - 1);
			if (end - start < buttonsToShow) {
				start = Math.max(1, end - buttonsToShow + 1);
			}
			List<Integer> pageNumbers = IntStream.rangeClosed(start, end).boxed().collect(Collectors.toList());
			model.addAttribute("pageNumbers", pageNumbers);
		}

		model.addAttribute("categoryPage", resultPage);
		model.addAttribute("currentPage", currentPage);
		model.addAttribute("pageSize", pageSize);

		return "admin/categories/searchpaginated";
	}

	@GetMapping("edit/{categoryId}")
	public ModelAndView edit(ModelMap model, @PathVariable("categoryId") Long categoryId) {
		Optional<CategoryEntity> optCategory = categoryService.findById(categoryId);
		CategoryModel cateModel = new CategoryModel();
		if (optCategory.isPresent()) {
			CategoryEntity entity = optCategory.get();
			BeanUtils.copyProperties(entity, cateModel);
			cateModel.setIsEdit(true);
			model.addAttribute("category", cateModel);
			return new ModelAndView("admin/categories/addOrEdit", model);
		}
		model.addAttribute("message", "Category is not existed!!!!");
		return new ModelAndView("forward:/admin/categories", model);
	}
}
