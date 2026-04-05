package com.library.utils;

import lombok.extern.slf4j.Slf4j;

/**
 * 位置工具类
 * 提供GPS坐标验证和距离计算等功能
 */
@Slf4j
public class LocationUtils {

    private static final int EARTH_RADIUS = 6371000; // 地球半径，单位：米

    /**
     * 计算两个GPS坐标之间的距离（米）
     * 使用Haversine公式计算地球表面两点间距离
     *
     * @param lat1 第一个点的纬度
     * @param lon1 第一个点的经度
     * @param lat2 第二个点的纬度
     * @param lon2 第二个点的经度
     * @return 距离（米）
     */
    public static double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        // 将角度转换为弧度
        double lat1Rad = Math.toRadians(lat1);
        double lon1Rad = Math.toRadians(lon1);
        double lat2Rad = Math.toRadians(lat2);
        double lon2Rad = Math.toRadians(lon2);

        // 计算差值
        double deltaLat = lat2Rad - lat1Rad;
        double deltaLon = lon2Rad - lon1Rad;

        // Haversine公式
        double a = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2) +
                   Math.cos(lat1Rad) * Math.cos(lat2Rad) *
                   Math.sin(deltaLon / 2) * Math.sin(deltaLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS * c;
    }

    /**
     * 验证GPS坐标的合理性
     *
     * @param latitude 纬度 (-90 ~ 90)
     * @param longitude 经度 (-180 ~ 180)
     * @return 是否有效
     */
    public static boolean isValidCoordinates(double latitude, double longitude) {
        return latitude >= -90 && latitude <= 90 &&
               longitude >= -180 && longitude <= 180;
    }

    /**
     * 检查位置精度是否足够
     *
     * @param accuracy 位置精度(米)
     * @param maxAccuracy 最大允许精度(米)
     * @return 是否精度足够
     */
    public static boolean isAccuracyAcceptable(Double accuracy, double maxAccuracy) {
        return accuracy == null || accuracy <= maxAccuracy;
    }

    /**
     * 计算坐标的边界范围
     * 用于查询附近的地点
     *
     * @param latitude 纬度
     * @param longitude 经度
     * @param radiusMeters 半径(米)
     * @return [minLat, maxLat, minLon, maxLon]
     */
    public static double[] getCoordinateBounds(double latitude, double longitude, double radiusMeters) {
        // 纬度每度约111km，经度每度约111km * cos(纬度)
        double latOffset = radiusMeters / 111000.0; // 约111km per degree latitude
        double lonOffset = radiusMeters / (111000.0 * Math.cos(Math.toRadians(latitude)));

        return new double[]{
            latitude - latOffset,  // minLat
            latitude + latOffset,  // maxLat
            longitude - lonOffset, // minLon
            longitude + lonOffset  // maxLon
        };
    }
}
