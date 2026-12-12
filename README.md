**提示：本软件有时候不知道为什么会被检测出中等危险，会被提示恶意应用。但是在[virustotal](https://www.virustotal.com)中是检测无病毒的**

鸣谢：[UIGF-org/mihoyo-api-collect 提供mihoyo的api参考](https://github.com/UIGF-org/mihoyo-api-collect)，
[Womsxd/MihoyoBBSTools 绝大部分签到内容由python转写为Java](https://github.com/Womsxd/MihoyoBBSTools)，
[YueHen14/skyland-auto-sign 森空岛签到转写](https://github.com/YueHen14/skyland-auto-sign)，
[jimmylizz/SRGachaLink 星铁vpn抓包转写](https://github.com/jimmylizz/SRGachaLink)，
[juliuskreutz/stardb-exporter 星铁密钥](https://github.com/juliuskreutz/stardb-exporter/blob/master/keys/hsr.json)，
[BTMuli/TeyvatGuide 扫码登录参考](https://github.com/BTMuli/TeyvatGuide)，
[4o3F/Ascent adb获取抽卡链接参考](https://github.com/4o3F/Ascent)，
 ~~[Android/Material3 组件样式](https://github.com/material-components/material-components-android)，~~ 
[google/gson JSON解析](https://github.com/google/gson)，
[square/okhttp HTTP请求](https://github.com/square/okhttp)，
 ~~[google/zxing 二维码生成](https://github.com/zxing/zxing)，~~
[nayuki/qrcodegen 二维码生成](https://github.com/nayuki/QR-Code-generator)，
[bumptech/glide 图片加载](https://github.com/bumptech/glide)，
[gzu-liyujiang/Android_CN_OAID 设备信息获取](https://github.com/gzu-liyujiang/Android_CN_OAID)，
[com.geetest.sensebot 极验验证码](https://mvnrepository.com/artifact/com.geetest.sensebot/sensebot/4.4.4)，
[luguoyixiazi/test_nine 自动过验证码参考](https://github.com/luguoyixiazi/test_nine) 同时接入huggingface上的部分现成模型，
 ~~[MikeOrtiz/TouchImageView 图片查看器](https://github.com/MikeOrtiz/TouchImageView)，~~ 
 ~~[yalantis/ucrop 图片裁剪](https://github.com/Yalantis/uCrop)，~~
[Kyant0/AndroidLiquidGlass 液态玻璃](https://github.com/Kyant0/AndroidLiquidGlass)，
以及AI的~~薛定谔的~~大力辅助。

非常非常简陋的APP，运行速度也非常缓慢。应该没人用（，写来玩的

由于鄙人不会设计，页面也做的比较丑 ~~（尽管使用了material3）~~

功能：

1. 米游社一键每日签到任务（包含米游币和游戏的签到）
2. 抽卡链接获取功能（登录后直接获取原神和绝区零的，可通过云游戏获取原神和星铁的）
    * 应该不会加分析了，直接导入到微信小程序吧
3. 国际版米游社游戏签到，没法测也不知道能不能运行

<mark>可以提功能，但是大概率不会加（</mark>

有bug也凑合用吧，提出来可能会解决？

---

运行参考图：

![header](pic/3.png)

---

---

更新日志：

2026.12.12

好吧自动过码会有Android和web不一致导致的风控问题，暂时就隐藏了。但是添加了星布谷地游戏相关的签到。

---

2026.11.25

添加了自动过验证码的功能（未测试），同时将cookie转成v2版本，添加adb获取抽卡链接的方式（暂时获取的是抽卡页面链接，实验性功能）

---

2026.11.14

闲的进行压缩和后台处理

---

2026.11.07

新添加更多登录方式，并尝试修复扫码登录方式

---

2026.11.06

根据推荐改为使用compose而非xml ~~（其实是闲的）~~

---

2026.09.27

添加电池优化，减少vpn被杀后台的概率（未测试）（可能吧……）

---

2026.09.19

添加了没什么用的定时任务（未测试是否可能被杀后台）

---

2026.09.20

添加了vpn抓包星铁的抽卡记录，感谢参考库：[jimmylizz/SRGachaLink 星铁vpn抓包转写](https://github.com/jimmylizz/SRGachaLink)和[juliuskreutz/stardb-exporter 星铁密钥](https://github.com/juliuskreutz/stardb-exporter/blob/master/keys/hsr.json)

---

2026.09.12

闲的重构界面和布局，改完ai味道更大了…也没加什么东西

---

2026.08.26

添加国服版账号密码登录 ~~，ai乱改了一通代码和布局~~

另，原本想看看星铁小程序能不能拿到抽卡链接，结果发现只能拿到5星的记录，老米在这里单独写了一个接口 ~~（老米真是可恶啊😡）~~

---

2026.06.29

添加没什么用的桌面小组件

---

2026.06.17

添加国际版米游社游戏签到，没法测也不知道能不能运行。同时添加更多语言，也没细看是否有问题。估计也没啥人用。

---

2026.06.12

并没有加任何实际上真正有用的东西，单纯是纯闲的

---

2026.05.28

删除没用的点赞等米游币任务（不得不说每日米游币给的是越来越少了），同时改了一点样式。用ai vibe coding了后台任务（也挺鸡肋的）

---

2026.03.21

添加终末地的签到，修正观看米游社图片的可能的内存泄漏问题，同时修改了一点点样式。

---

2026.03.06

突然发现好像之前的LK2参数错了一个字母，但是不知道为什么只有获取抽卡链接的时候才报了错，米游社日常签到功能却没有报错，正常运行…

---

2026.01.18

时间减屎2。并尽量调整了一下样式，尽管还是~~有点~~挺丑。同样为了俺方便加了一个森空岛的签到功能（

---

2026.01.12

突然发现被自己手机识别成病毒了…关键还不说具体是哪个东西，估摸着应该是OAID库的原因，~~调整一下~~尽量减少看看先，现在属于有毒与没毒的叠加态（有概率报毒）。谁知道Android.Riskware.Gray.VPN.B.YYTS这个是啥问题可以可以和俺说一声（

---

2026.01.11

2026新年新气象，见鬼了怎么能写出这么屎的代码

---

2025.12.15

原本想调一个后台运行的，结果验证码似乎不太好搞，那就不搞了（，等个一分钟应该也算可以了🤔有空整理一下屎山代码

---

2025.09.06

~~原本想加一个微信原神小程序的，结果发现要code，就懒得再搞了，这里mark一下有兴趣的可以看看：~~ 已无效，原神 小程序不再更新

* GET https://hk4e-api.mihoyo.com/event/doorman/v1/event/wechat_shop/wechatmp/exchange?app=event&client_name=wechat_shop&platform=wechatmp&code=
    * 后面的code可能是微信小程序的code？
    * header：
      ![header](pic/1.png)
    * 返回值
```json
{
  "retcode": 0,
  "message": "OK",
  "data": {
    "token": "nuzYa67o"
  }
}
```    

* POST https://hk4e-api.mihoyo.com/event/weixinpointsmall/sign
    * header中需要添加刚刚返回的token -> x-rpc-token:
    * header：
      ![header](pic/2.png)
    * 返回值
```json
{
  "retcode": 0,
  "message": "OK",
  "data": {
    "coin": 5,
    "total_coin": 825,
    "tasks": [
      {
        "task_config_id": 1001,
        "status": "TS_DONE",
        "desc": "3",
        "icon": "https://fastcdn.mihoyo.com/static-resource-v2/2024/06/14/881b6e74975a2989f0a119427871e5be_3617327020012540585.png",
        "icon_detail": "https://fastcdn.mihoyo.com/static-resource-v2/2024/06/14/3eb599a723bfe9ef09e6fc478c8262d0_9119262560095512903.png",
        "award_desc": "摩拉×20000"
      },
      {
        "task_config_id": 1002,
        "status": "TS_DONE",
        "desc": "5",
        "icon": "https://fastcdn.mihoyo.com/static-resource-v2/2024/06/14/ebf1ca1f83d719c1778b8d01fb0e8115_1027578354241986805.png",
        "icon_detail": "https://fastcdn.mihoyo.com/static-resource-v2/2024/06/14/8a979fd2e075e5f60959a4d8f5dfc536_7772729234138631324.png",
        "award_desc": "甜甜花酿鸡×3"
      },
      {
        "task_config_id": 1003,
        "status": "TS_DOING",
        "desc": "7",
        "icon": "https://fastcdn.mihoyo.com/static-resource-v2/2024/06/14/1ae7961356e21dfe3d8f3b66b67ba852_6570677886805205025.png",
        "icon_detail": "https://fastcdn.mihoyo.com/static-resource-v2/2024/06/14/ddcb604c9085c4b7357e278fd76aa573_7905595052265201036.png",
        "award_desc": "冒险家的经验×5"
      },
      {
        "task_config_id": 1004,
        "status": "TS_DOING",
        "desc": "9",
        "icon": "https://fastcdn.mihoyo.com/static-resource-v2/2024/06/14/881b6e74975a2989f0a119427871e5be_3617327020012540585.png",
        "icon_detail": "https://fastcdn.mihoyo.com/static-resource-v2/2024/06/14/e662b4cd949e7ad23967d65962468a0e_7919866827787859077.png",
        "award_desc": "大英雄的经验×3"
      }
    ],
    "sign_days": 5,
    "continue_sign_days": 5
  }
}
```

---

2025.09.04

本来还想加一个米游社里战绩功能的，抓不到，懒了，不搞了（
