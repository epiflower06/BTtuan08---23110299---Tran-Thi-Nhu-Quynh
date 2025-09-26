package vn.iotstar.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import vn.iotstar.entity.CategoryEntity;

public interface ICategoryService {

    <S extends CategoryEntity> S save(S entity);

    List<CategoryEntity> findAll();

    Page<CategoryEntity> findAll(Pageable pageable);

    List<CategoryEntity> findAll(Sort sort);

    List<CategoryEntity> findAllById(Iterable<Long> ids);

    Optional<CategoryEntity> findById(Long id);

    <S extends CategoryEntity> Optional<S> findOne(Example<S> example);

    long count();

    void delete(CategoryEntity entity);

    void deleteAll();

    // search theo CategoryName
    List<CategoryEntity> findByCategoryNameContaining(String categoryName);

    Page<CategoryEntity> findByCategoryNameContaining(String categoryName, Pageable pageable);

	void deleteById(Long id);
}
