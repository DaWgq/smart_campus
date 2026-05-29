package com.smartcampus.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.entity.LeaveInfo;
import com.smartcampus.mapper.LeaveInfoMapper;
import com.smartcampus.service.LeaveInfoService;
import org.springframework.stereotype.Service;

@Service
public class LeaveInfoServiceImpl extends ServiceImpl<LeaveInfoMapper, LeaveInfo> implements LeaveInfoService {
}
