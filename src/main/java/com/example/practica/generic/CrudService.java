package com.example.practica.generic;

import org.springframework.stereotype.Service;

import java.util.Optional;


public interface CrudService<T, ID> {
    T save(T t);
    T update(T t);
    void delete(ID id);
    Optional<T> read(ID id);
    Iterable<T> findAll();
}
