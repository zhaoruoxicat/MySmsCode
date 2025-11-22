# 我的验证码（MySmsCode）

一个可以在 Android 手机上显示悬浮窗验证码的小工具。  
需要配合服务器端项目 **SMS-Forwarder** 使用。

## 1. SMS-Forwarder 是什么？

需要自行准备 PHP 和 MySQL 环境并安装 SMS-Forwarder：
https://github.com/zhaoruoxicat/SMS-Forwarder

## 2. 这个 APP 能做什么？

- 从服务器读取最新验证码  
- 在屏幕上以悬浮窗显示  
- 可拖动位置  
- 点击复制验证码  
- 手动刷新  
- 关闭浮窗  
![Screenshot_2025-11-22-15-08-52-241_com miui home](https://github.com/user-attachments/assets/5895fa05-b135-406d-851e-c6fdb1f44802)

## 3. 支持的 Android 版本

- Android 8.0 及以上  
- 需要开启系统“悬浮窗权限”

## 4. 使用步骤

### 第一步：准备服务器  
搭建好 SMS-Forwarder，并能访问例如：  
```
https://你的域名/
```
并准备好 token。

### 第二步：安装 APK  
把 APK 安装到安卓手机。

### 第三步：首次打开填写：  
- API 地址（不含 token）  
- Token
![Screenshot_2025-11-22-15-06-57-198_my sms code](https://github.com/user-attachments/assets/e9942ebc-d9d2-4068-83ca-bbea17d460ba)

### 第四步：允许悬浮窗权限  

### 第五步：查看浮窗验证码  
可复制、刷新、拖动、关闭。

## 5. 免责声明
- 本 APP 不包含服务器端  
- 不上传、不收集任何个人数据  
