package com.example.shop.controller;

import com.example.shop.service.BusinessException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

@ControllerAdvice
public class GlobalExceptionHandler {

    /** 业务异常：把提示信息展示到错误页 */
    @ExceptionHandler(BusinessException.class)
    public ModelAndView handleBusiness(BusinessException ex) {
        ModelAndView mv = new ModelAndView("error");
        mv.addObject("message", ex.getMessage());
        return mv;
    }

    /** 兜底异常 */
    @ExceptionHandler(Exception.class)
    public ModelAndView handleOther(Exception ex) {
        ModelAndView mv = new ModelAndView("error");
        mv.addObject("message", "系统繁忙，请稍后重试");
        mv.addObject("detail", ex.toString());
        return mv;
    }
}
