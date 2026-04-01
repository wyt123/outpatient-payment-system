package com.hospital.payment.mapper;

import com.hospital.payment.entity.Window;
import com.hospital.payment.dto.WindowQueryRequest;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface WindowMapper {
    
    /**
     * 根据ID查询窗口
     */
    Window selectById(@Param("id") Long id);
    
    /**
     * 根据窗口编号查询窗口
     */
    Window selectByWindowCode(@Param("windowCode") String windowCode);
    
    /**
     * 根据收费窗口IP地址查询窗口
     */
    Window selectByCashierIpAddress(@Param("cashierIpAddress") String cashierIpAddress);
    
    /**
     * 根据显示屏IP地址查询窗口
     */
    Window selectByDisplayIpAddress(@Param("displayIpAddress") String displayIpAddress);
    
    /**
     * 分页查询窗口列表
     */
    List<Window> selectByQuery(WindowQueryRequest query);
    
    /**
     * 查询窗口总数
     */
    long countByQuery(WindowQueryRequest query);
    
    /**
     * 新增窗口
     */
    int insert(Window window);
    
    /**
     * 更新窗口
     */
    int updateById(Window window);
    
    /**
     * 删除窗口
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 批量更新窗口在线状态
     */
    int batchUpdateOnlineStatus(@Param("windowId") Long windowId, @Param("onlineStatus") Integer onlineStatus);
    
    /**
     * 查询所有窗口
     */
    List<Window> selectAllWindows();
}