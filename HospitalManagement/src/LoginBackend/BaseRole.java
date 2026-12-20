/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package LoginBackend;

import java.util.HashSet;
import java.util.*;

/**
 *
 * @author HP
 */
public abstract class BaseRole implements Role {

    private final String name;
    private final Set<String> allowed = new HashSet<>();

    protected BaseRole(String name, String... keys) {
        this.name = name;
        for (String key : keys) {
            allowed.add(key);
        }
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public boolean can(String key) {
        if (allowed.contains(key)) {
            return true;

        }
        return false;
    }
}
