package com.utum.map.domain.model.mobile;

import java.util.Objects;

/**
 * @创建时间 : 2023/10/7
 * @作者 : huangboran
 * @类描述 : 素描
 **/
public class Sketch {
    private String name;
    private String path;
    private String time;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Sketch)) return false;
        Sketch sketch = (Sketch) o;
        return Objects.equals(name, sketch.name) && Objects.equals(path, sketch.path) && Objects.equals(time, sketch.time);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, path, time);
    }

    @Override
    public String toString() {
        return "Sketch{" +
                "name='" + name + '\'' +
                ", path='" + path + '\'' +
                ", time='" + time + '\'' +
                '}';
    }
}
