package com.smartbite.utils;

import java.util.ArrayList;
import java.util.List;

public class Repository<T> {
    private List<T> records = new ArrayList<>();

    public void add(T item) {
        records.add(item);
    }

    public List<T> getAll() {
        return records;
    }

    public int count() {
        return records.size();
    }
}