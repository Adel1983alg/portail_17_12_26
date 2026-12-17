package dz.ba.portail.infra.model;


import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/**
 * Created by azzouz belattar on 9/7/20.
 * 
 */
public class Filter<T extends Serializable> {
    private T entity;
    private int first;
    private int pageSize;
    private String sortField;
    private SortOrder1 sortOrder;
    private Map<String, Object> params = new HashMap<String, Object>();


    public Filter() {
    }

    public Filter(T entity) {
        this.entity = entity;
    }

    public Filter<T> setFirst(int first) {
        this.first = first;
        return this;
    }

    public int getFirst() {
        return first;
    }

    public Filter<T> setPageSize(int pageSize) {
        this.pageSize = pageSize;
        return this;
    }

    public int getPageSize() {
        return pageSize;
    }

    public Filter<T> setSortField(String sortField) {
        this.sortField = sortField;
        return this;
    }

    public String getSortField() {
        return sortField;
    }

    public Filter<T> setSortOrder(SortOrder1 sortOrder) {
        this.sortOrder = sortOrder;
        return this;
    }

    public SortOrder1 getSortOrder() {
        return sortOrder;
    }

    public Filter<T> setParams(Map<String, Object> params) {
        this.params = params;
        return this;
    }

    public Map<String, Object> getParams() {
        return params;
    }

    public T getEntity() {
        return entity;
    }

    public Filter<T> setEntity(T entity) {
        this.entity = entity;
        return this;
    }

    public Filter<T> addParam(String key, Object value) {
        getParams().put(key, value);
        return this;
    }

    public boolean hasParam(String key) {
        return getParams().containsKey(key) && getParam(key) != null;
    }

    public Object getParam(String key) {
        return getParams().get(key);
    }
}
