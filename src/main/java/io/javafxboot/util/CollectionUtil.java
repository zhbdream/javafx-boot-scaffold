package io.javafxboot.util;

import java.util.*;

/**
 * 集合工具类
 * 提供常用的集合操作方法
 *
 * @author ceadeal
 * @date 2024
 */
public class CollectionUtil {
    
    /**
     * 判断集合是否为空
     */
    public static boolean isEmpty(Collection<?> collection) {
        return collection == null || collection.isEmpty();
    }
    
    /**
     * 判断集合是否不为空
     */
    public static boolean isNotEmpty(Collection<?> collection) {
        return !isEmpty(collection);
    }
    
    /**
     * 判断Map是否为空
     */
    public static boolean isEmpty(Map<?, ?> map) {
        return map == null || map.isEmpty();
    }
    
    /**
     * 判断Map是否不为空
     */
    public static boolean isNotEmpty(Map<?, ?> map) {
        return !isEmpty(map);
    }
    
    /**
     * 判断数组是否为空
     */
    public static boolean isEmpty(Object[] array) {
        return array == null || array.length == 0;
    }
    
    /**
     * 判断数组是否不为空
     */
    public static boolean isNotEmpty(Object[] array) {
        return !isEmpty(array);
    }
    
    /**
     * 获取集合大小（null安全）
     */
    public static int size(Collection<?> collection) {
        return collection == null ? 0 : collection.size();
    }
    
    /**
     * 获取Map大小（null安全）
     */
    public static int size(Map<?, ?> map) {
        return map == null ? 0 : map.size();
    }
    
    /**
     * 获取数组长度（null安全）
     */
    public static int length(Object[] array) {
        return array == null ? 0 : array.length;
    }
    
    /**
     * 创建ArrayList
     */
    public static <T> List<T> newArrayList() {
        return new ArrayList<>();
    }
    
    /**
     * 创建ArrayList（带初始元素）
     */
    @SafeVarargs
    public static <T> List<T> newArrayList(T... elements) {
        List<T> list = new ArrayList<>();
        if (elements != null) {
            Collections.addAll(list, elements);
        }
        return list;
    }
    
    /**
     * 创建LinkedList
     */
    public static <T> List<T> newLinkedList() {
        return new LinkedList<>();
    }
    
    /**
     * 创建HashSet
     */
    public static <T> Set<T> newHashSet() {
        return new HashSet<>();
    }
    
    /**
     * 创建HashSet（带初始元素）
     */
    @SafeVarargs
    public static <T> Set<T> newHashSet(T... elements) {
        Set<T> set = new HashSet<>();
        if (elements != null) {
            Collections.addAll(set, elements);
        }
        return set;
    }
    
    /**
     * 创建HashMap
     */
    public static <K, V> Map<K, V> newHashMap() {
        return new HashMap<>();
    }
    
    /**
     * 数组转List
     */
    public static <T> List<T> arrayToList(T[] array) {
        if (array == null) {
            return null;
        }
        return new ArrayList<>(Arrays.asList(array));
    }
    
    /**
     * List转数组
     */
    public static <T> T[] listToArray(List<T> list, Class<T> clazz) {
        if (list == null) {
            return null;
        }
        @SuppressWarnings("unchecked")
        T[] array = (T[]) java.lang.reflect.Array.newInstance(clazz, list.size());
        return list.toArray(array);
    }
    
    /**
     * 集合转数组
     */
    public static <T> T[] collectionToArray(Collection<T> collection, Class<T> clazz) {
        if (collection == null) {
            return null;
        }
        @SuppressWarnings("unchecked")
        T[] array = (T[]) java.lang.reflect.Array.newInstance(clazz, collection.size());
        return collection.toArray(array);
    }
    
    /**
     * 判断集合是否包含指定元素
     */
    public static <T> boolean contains(Collection<T> collection, T element) {
        if (collection == null) {
            return false;
        }
        return collection.contains(element);
    }
    
    /**
     * 判断集合是否包含所有指定元素
     */
    public static <T> boolean containsAll(Collection<T> collection, Collection<T> elements) {
        if (collection == null || elements == null) {
            return false;
        }
        return collection.containsAll(elements);
    }
    
    /**
     * 获取集合的第一个元素
     */
    public static <T> T getFirst(Collection<T> collection) {
        if (isEmpty(collection)) {
            return null;
        }
        if (collection instanceof List) {
            return ((List<T>) collection).get(0);
        }
        return collection.iterator().next();
    }
    
    /**
     * 获取集合的最后一个元素
     */
    public static <T> T getLast(Collection<T> collection) {
        if (isEmpty(collection)) {
            return null;
        }
        if (collection instanceof List) {
            List<T> list = (List<T>) collection;
            return list.get(list.size() - 1);
        }
        T last = null;
        for (T element : collection) {
            last = element;
        }
        return last;
    }
    
    /**
     * 去重（保持顺序）
     */
    public static <T> List<T> distinct(List<T> list) {
        if (isEmpty(list)) {
            return list;
        }
        LinkedHashSet<T> set = new LinkedHashSet<>(list);
        return new ArrayList<>(set);
    }
    
    /**
     * 反转List
     */
    public static <T> List<T> reverse(List<T> list) {
        if (isEmpty(list)) {
            return list;
        }
        List<T> reversed = new ArrayList<>(list);
        Collections.reverse(reversed);
        return reversed;
    }
    
    /**
     * 分页获取List
     */
    public static <T> List<T> page(List<T> list, int pageNum, int pageSize) {
        if (isEmpty(list)) {
            return new ArrayList<>();
        }
        int start = (pageNum - 1) * pageSize;
        int end = Math.min(start + pageSize, list.size());
        if (start >= list.size()) {
            return new ArrayList<>();
        }
        return new ArrayList<>(list.subList(start, end));
    }
}

