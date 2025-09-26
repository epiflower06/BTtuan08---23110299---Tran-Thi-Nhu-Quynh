package vn.iotstar.model;

import jakarta.validation.constraints.NotBlank;

public class CategoryModel {
    private Long categoryId;

    @NotBlank(message = "Category name is required")
    private String categoryName;

    private String images;

    private Boolean status;

    private Long userId;

    // true nếu đang edit
    private boolean isEdit = false;

    // getters & setters
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getImages() { return images; }
    public void setImages(String images) { this.images = images; }

    public Boolean getStatus() { return status; }
    public void setStatus(Boolean status) { this.status = status; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public boolean getIsEdit() { return isEdit; }
    public void setIsEdit(boolean isEdit) { this.isEdit = isEdit; }
}
