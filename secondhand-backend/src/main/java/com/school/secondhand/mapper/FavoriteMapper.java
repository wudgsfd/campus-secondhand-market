package com.school.secondhand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.school.secondhand.entity.Favorite;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface FavoriteMapper extends BaseMapper<Favorite> {
}
