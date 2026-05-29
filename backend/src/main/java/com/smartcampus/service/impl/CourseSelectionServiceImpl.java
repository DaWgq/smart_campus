package com.smartcampus.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.entity.CourseSelection;
import com.smartcampus.mapper.CourseSelectionMapper;
import com.smartcampus.service.CourseSelectionService;
import org.springframework.stereotype.Service;

@Service
public class CourseSelectionServiceImpl extends ServiceImpl<CourseSelectionMapper, CourseSelection> implements CourseSelectionService {
}
