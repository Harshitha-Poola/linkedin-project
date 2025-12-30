package com.project.linkedIn.notification_service.auth;


public class UserContextHolder {


    //threadlocal will store info until the thread destroys.it doesnt share informatin to another thread
    private static final ThreadLocal<Long> currentUserId=new ThreadLocal<>();

    public static Long getCurrentUserId(){
        return currentUserId.get();
    }

  static void setCurrentUserId(Long userId){
        currentUserId.set(userId);
  }
  static void clear(){
        currentUserId.remove();
  }


}
