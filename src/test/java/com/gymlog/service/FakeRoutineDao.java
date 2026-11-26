package com.gymlog.service;

import com.gymlog.dao.RoutineDao;
import com.gymlog.model.Routine;
import com.gymlog.model.RoutineItem;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** An in-memory RoutineDao. */
class FakeRoutineDao implements RoutineDao {
    private final Map<Integer, Routine> rows = new LinkedHashMap<>();
    private int nextId = 1;

    @Override
    public List<Routine> findAll() {
        List<Routine> list = new ArrayList<>(rows.values());
        list.sort(Comparator.comparing(Routine::name));
        return list;
    }

    @Override
    public Routine findById(int id) {
        return rows.get(id);
    }

    @Override
    public Routine findByName(String name) {
        return rows.values().stream().filter(r -> r.name().equalsIgnoreCase(name)).findFirst().orElse(null);
    }

    @Override
    public int insert(String name) {
        int id = nextId++;
        rows.put(id, new Routine(id, name, List.of()));
        return id;
    }

    @Override
    public boolean rename(int id, String name) {
        Routine r = rows.get(id);
        if (r == null) {
            return false;
        }
        rows.put(id, new Routine(id, name, r.items()));
        return true;
    }

    @Override
    public boolean delete(int id) {
        return rows.remove(id) != null;
    }

    @Override
    public void saveItems(int routineId, List<RoutineItem> items) {
        Routine r = rows.get(routineId);
        rows.put(routineId, new Routine(routineId, r.name(), List.copyOf(items)));
    }
}
