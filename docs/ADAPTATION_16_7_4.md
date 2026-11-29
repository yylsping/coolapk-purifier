# 酷安 16.7.4 适配记录

宿主 16.7.4（2611261），模块 2.10.0（22），设备 PLQ110 / Android 17。
功能已通过自主验收及维护者人工核验；阅读物待人工核验，尚未发布。

## 静态目标审查

原始 APK 为壳。覆盖安装后，从实际宿主 UID 的主进程读取运行时业务 DEX，
恢复十份业务分片，共 95,069 类。完整 magic 的其他映射没有混入业务输入。
分析副本的头部校验修复不修改设备内存。MT 工作区也核对了版本和类数量。

离线生成器显式以 16.7.3 为 baseline；对歧义候选另行核对布局静态字段、
构造器、实例数据字段与 binder cast。新增独立精确版本 profile，原有六版
profile 的内容逐项一致；未放宽版本边界或改用相邻版本猜测。

| 目标 | 16.7.4 审查结果 |
| --- | --- |
| detailSponsor / detailSponsorUi | getter 与详情赞助 terminal 契约保留 |
| replySponsor | `t55.U+0785(Object)`；U+0789 对应 `item_reply_self_draw` |
| sameTopic | `MainV8ListFragment.onInsertRecommendListEvent(y57)` |
| topicDeviceRecommend | `zj4.U+078E(Feed,zj4,Composer,int)` |
| topicDeviceRecommendUi | `g05.U+052D(Modifier,FeedTarget,FeedDetailV13ViewModel,Composer,int)` |
| autoComment / autoCommentPrompt | 控制器与 terminal 契约保留 |
| relatedData / relatedIconListUi / relatedContentUi | observe-only getter、子类归属与 terminal 契约保留 |
| searchHotCapsuleUi | `bw.U+0785(Object)`；Card 实例字段；`item_capsule_list` |
| searchHotWordsUi | `t5f.U+0785(Object)`；构造器尾参 `ga7`；`search_hot` |
| searchHotRankingsUi | `s5f.U+0785(Object)`；构造器尾参 `ga7,m24`；`search_hot_list_card` |
| bottomNavigation | 十五参展示入口；配置 `bx8`、条目 `uk`、发布槽 `mx8` |
| hostUpgrade | 仓库 `pb2.U+087E`，下载调度 `ActionManager.U+0CF1`；其余升级入口契约保留 |

## 更新日志与底栏

本版更新日志包含首页底部 TAB 层级修复和私信底栏玻璃效果。对模块直接相关的
主底栏核对了展示入口、`at1.U+0588` 十八参通用玻璃入口、`at1.U+0529`
十五参内容 lambda，以及布局、光学、颜色和回调类型。

内容 lambda 仍以参数 1 的页面槽列表、参数 2 的选中位置和参数 6/7 的内容色
区分普通/强调捕获层。布局对象为 `f29`，光学为二十项，布局参数为八项。
继续复用原生 shader、布局、拖动和点击；共用玻璃的处理受主底栏列表归属约束。

更新日志中动态图拼图、静音视频、快讯回顶及外置存储选图未新增对应净化开关，
本次也没有修改这些业务路径。

## 隐藏首页后的观察器生命周期

首轮三十种合法组合及正常点击通过后，额外的「隐藏首页冷启动到数码 → 返回
首页 → 再切回数码」连续两次触发宿主异常：`Observer was not registered`。
原生五入口的首页/数码往返对照正常。

MT 验证 `nw5.U+0780(y8j)` 在更换 ViewPager 时会先注销字段 U+052F 保存的
适配器上的 U+0560 观察器，再注册新观察器。实机确认存在保存的观察器已不在
该适配器真实注册表中的失效引用。

仅 16.7.4 profile 声明可选 `bottomNavigation.observerGuard`，且仅隐藏首页时
安装这一业务 hook。安装前完整核对方法、可写引用字段、PagerAdapter 的
DataSetObservable 及其 List 注册表。调用原生绑定前，只在注册表确实不含
该观察器时清理宿主 binder 的两个失效引用；不改注册表，不移除其他观察器，
继续原生注销、注册和页面切换。不捕获并吞掉原生业务异常，不新增平台全局 hook。

修复后的 Release 直接记录了 `registryMembership=false`，上述往返连续三次
成功，进程和原生选中状态保持正常。单测另外覆盖有效引用透传、其他观察器保留、
失效清理的幂等性、空引用和读取失败时不修改状态。旧六版不声明此契约。

## 自主验收

| 检查 | 结果 |
| --- | --- |
| 现有十二项功能 | 完整目标运行时校验通过；开启/关闭安装状态及原生恢复通过 |
| 精简底栏 | 修复前后分别执行三十种合法组合；修复后每个保留页面的点击与选中状态均通过 |
| 隐藏首页生命周期 | 数码往返连续三次通过；发现、我的作为冷启动首页面的返回/切换通过 |
| 设置 | 原生入口单一；只读打开不写配置；GUI 开关双向保存、子项展开与末页保护通过 |
| 搜索 | 两个开关全部四种组合通过；热词与热榜独立，搜索历史保留 |
| 酷安更新 | 开启时真实检查/缓存弹窗/手动检查拦截；关闭后原生检查返回“已是最新版本” |
| 原生页面与外观 | 发布打开/取消、头像长按及原生单击、玻璃拖动、深浅色、私信页面及输入底栏通过 |
| 冷启动终态 | 矩阵逐轮取得 READY 和 frameworkActive=false；缺少日志的轮次另行重采 |
| 构建 | JDK 17；Debug / Compatible / Release 各 437 项测试通过；生成器 3 项通过 |
| 架构与签名 | Release lint 0 错误、14 警告；架构 gate 0 失败；原有正式证书 v2 签名通过 |

已直接检查三十组合截图拼图、搜索组合对照、深浅色截图和拖动录像抽帧，
没有仅凭 hook 安装日志推断显示、点击或玻璃表现。

本轮真实服务端日志包含开屏、信息流、回复赞助、自动评论、话题/机型推荐、
相关推荐、同话题动态、搜索及升级检查的实际修改记录。帖子内推广未取得
`sponsorForFeedDetail` 目标样本；实际观察到的 `iconListCard` 按既有规则保留。
该功能依据不变的业务调用链、完整运行时契约和策略测试确认适配，不将安装成功
等同于非空赞助样本验证。升级下载部分核对静态调用链、运行时契约与策略测试，
没有启动真实升级下载任务。

## 本地交付与设备状态

交付版本为 2.10.0（22）。本地 `dist/` 保存 APK、mapping、SHA-256 及机器可读
验收结果。源码检查点后的重新打包仅用于更新 VCS 元数据，并逐 ZIP 条目核对
与实机验收候选的代码、资源及目标资产一致，再覆盖安装作最终启动检查。

设备保留酷安 16.7.4、原有登录和净化选择（底栏 mask=14）；测试临时选项与
夜间模式恢复原状。未清除应用数据、修改 LSPosed 启用/作用域、重启手机或
LSPosed 守护进程。安装使用 staging + root pm，仅重启作用域应用。

设备侧调试文件位于 `/data/local/tmp/processing/`，本地原始证据位于忽略目录
`processing-16.7.4/`。MT 只允许其 Home，故另放置必要的只读分析 APK，未把它
作为应用安装。源码与安装包仅在本地保存，后续发布仍需维护者明确授权。
