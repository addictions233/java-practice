package com.one.es.v7.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.one.es.v7.entity.NBAPlayer;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface NBAPlayerMapper extends BaseMapper<NBAPlayer> {

    @Select("select * from nba_player")
    List<NBAPlayer> selectAll();
}
