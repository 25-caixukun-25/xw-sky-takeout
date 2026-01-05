package com.sky.controller.admin;


import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;


@RequestMapping("/admin/dish")
@RestController
@Slf4j
public class DishController {

    @Autowired
    private DishService dishService;

    @Autowired
    private RedisTemplate redisTemplate;


    //根据分类id查询菜品
    @GetMapping("/list")
    @ApiOperation("根据分类id查询菜品")
    public Result list(Long categoryId){
        List<Dish> list = dishService.getByCategoryId(categoryId);
        return Result.success(list);
    }

    //菜品的起售和停售
    @PostMapping("/status/{status}")
    @ApiOperation("菜品的起售和停售")
    public Result statusAndNoStatus(@PathVariable Integer status,Long id){
        dishService.updateStatus(status ,id);
        cleanCache("dish_*");
        return Result.success();
    }

    //修改菜品数据
    @PutMapping
    @ApiOperation("修改菜品")
    public Result update(DishDTO dishDTO){
        dishService.updateAndFlavor(dishDTO);
        cleanCache("dish_*");
        return Result.success();
    }

    //查询回显
    @GetMapping("/{id}")
    @ApiOperation("查询回显")
    public Result getById(@PathVariable Long id){
        DishVO dishVO = dishService.getById(id);
        return Result.success(dishVO);
    }

    //删除菜品以及菜品口味
    @DeleteMapping
    @ApiOperation("删除菜品")
    public Result deleteById(@RequestParam List<Long> ids){
        dishService.deleteById(ids);
        cleanCache("dish_*");
        return Result.success();
    }


    //菜品分页查询
    @GetMapping("/page")
    @ApiOperation("菜品分页查询")
    public Result page(DishPageQueryDTO dishPageQueryDTO){
        log.info("分页查询，参数：{}", dishPageQueryDTO);
        PageResult page = dishService.page(dishPageQueryDTO);

        return Result.success(page);
    }


    //新增菜品以及菜品口味
    @PostMapping
    @ApiOperation("新增菜品")
    public Result save(@RequestBody DishDTO dishDTO){
        log.info("新增菜品：{}", dishDTO);
        dishService.saveWithFlavor(dishDTO);
        String key = "dish_" + dishDTO.getCategoryId();
        cleanCache(key);
        return Result.success();
    }

    //清理所有缓存数据
    private void cleanCache(String patter){
        Set keys = redisTemplate.keys(patter);
        redisTemplate.delete(keys);
    }

}
