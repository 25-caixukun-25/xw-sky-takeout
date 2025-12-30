package com.sky.service;

import com.sky.dto.SetmealDTO;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.entity.Setmeal;
import com.sky.result.PageResult;
import com.sky.vo.DishItemVO;
import com.sky.vo.SetmealVO;

import java.util.List;

public interface SetmealService {
    //分页查询
    PageResult page(SetmealPageQueryDTO setmealPageQueryDTO);

    SetmealVO getByIdAndDish(Long id);

    void update(SetmealDTO setmealDTO);


    void save(SetmealDTO setmealDTO);

    void startOrStop(Integer status, Long id);

    void DeleteByIds(List<Long> ids);

    List<Setmeal> list(Setmeal setmeal);

    List<DishItemVO> getDishItemById(Long id);
}
