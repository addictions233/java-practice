package com.one.es.v7.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.one.es.v7.entity.NBAPlayer;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public interface NBAPlayerService extends IService<NBAPlayer> {
     boolean addPlayer(NBAPlayer player, String id) throws IOException;

    Map<String,Object> getPlayer(String id) throws IOException;

    boolean updatePlayer(NBAPlayer player,String id) throws IOException;

    boolean deletePlayer(String id) throws IOException;

    boolean deleteAllPlayer() throws IOException;

    boolean importAll() throws IOException;

    List<NBAPlayer> searchMatch(String key, String value) throws IOException;

    List<NBAPlayer> searchTerm(String key,String value) throws IOException;

    List<NBAPlayer> searchMatchPrefix(String key,String value) throws IOException;


}
