package com.smartcampus.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.entity.SysMenu;
import com.smartcampus.mapper.SysMenuMapper;
import com.smartcampus.service.SysMenuService;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SysMenuServiceImpl extends ServiceImpl<SysMenuMapper, SysMenu> implements SysMenuService {

    @Override
    public List<SysMenu> getMenuTree() {
        List<SysMenu> all = list(new LambdaQueryWrapper<SysMenu>()
                .eq(SysMenu::getVisible, 1)
                .orderByAsc(SysMenu::getSortOrder));
        List<SysMenu> parents = all.stream()
                .filter(m -> m.getParentId() == 0)
                .collect(Collectors.toList());
        for (SysMenu parent : parents) {
            parent.setChildren(all.stream()
                    .filter(m -> m.getParentId().equals(parent.getId()))
                    .collect(Collectors.toList()));
        }
        return parents;
    }
}
