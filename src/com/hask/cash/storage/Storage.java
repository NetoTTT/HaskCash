package com.hask.cash.storage;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface Storage {

    void initialize() throws Exception;

    void close();

    String getType();

    double getCash(UUID uuid);

    void setCash(UUID uuid, double value);

    void addCash(UUID uuid, double value);

    boolean removeCash(UUID uuid, double value);

    boolean hasCash(UUID uuid, double value);

    List<Map.Entry<UUID, Double>> getTop(int limit);

}
