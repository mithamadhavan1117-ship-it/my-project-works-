package com.beautyzone.controller;

import com.beautyzone.exception.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.FlashMap;
import org.springframework.web.servlet.FlashMapManager;
import org.springframework.web.servlet.support.RequestContextUtils;

/** Turns rule violations into a friendly flash message on the page the person came from. */
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public String handleBusiness(BusinessException ex, HttpServletRequest req, HttpServletResponse res) {
        return redirectBack(ex.getMessage(), req, res);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String handleUpload(HttpServletRequest req, HttpServletResponse res) {
        return redirectBack("That image is too large. Please upload a file under 5 MB.", req, res);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public String handleIntegrity(HttpServletRequest req, HttpServletResponse res) {
        return redirectBack("That change conflicts with existing records (for example a duplicate or an item in use).",
                req, res);
    }

    private String redirectBack(String message, HttpServletRequest req, HttpServletResponse res) {
        FlashMap flash = new FlashMap();
        flash.put("error", message);
        FlashMapManager manager = RequestContextUtils.getFlashMapManager(req);
        if (manager != null) {
            manager.saveOutputFlashMap(flash, req, res);
        }
        String referer = req.getHeader("Referer");
        boolean sameSite = referer != null && referer.contains("://" + req.getServerName());
        return "redirect:" + (sameSite ? referer : "/");
    }
}
