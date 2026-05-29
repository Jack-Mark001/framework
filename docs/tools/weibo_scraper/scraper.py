# -*- coding: utf-8 -*-
"""
微博/百度/知乎 热门话题爬虫 → 自动上传到 Framework 文档系统
============================================================
用法: python scraper.py
零依赖，只用 Python 标准库，无需 pip install 任何东西
"""

import json
import time
import sys
import os
import random
import urllib.request
import urllib.error
import tempfile

# ============================================================
# 配置
# ============================================================
BACKEND_HOST = "http://localhost:8080"
ADMIN_USER = "admin"
ADMIN_PASS = "123456"
FETCH_COUNT = 30


def print_green(msg):
    print(f"\033[92m{msg}\033[0m")

def print_red(msg):
    print(f"\033[91m{msg}\033[0m")

def print_cyan(msg):
    print(f"\033[96m{msg}\033[0m")

def print_yellow(msg):
    print(f"\033[93m{msg}\033[0m")


# ============================================================
# 简易 HTTP 客户端（基于 urllib，无外部依赖）
# ============================================================
class HttpClient:
    @staticmethod
    def get(url, headers=None, timeout=15):
        req = urllib.request.Request(url, headers=headers or {})
        req.add_header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
        try:
            with urllib.request.urlopen(req, timeout=timeout) as resp:
                return resp.read().decode("utf-8"), resp.status
        except urllib.error.HTTPError as e:
            return e.read().decode("utf-8", errors="replace"), e.code
        except Exception as e:
            raise e

    @staticmethod
    def post(url, data=None, json_data=None, headers=None, files=None, timeout=15):
        hdrs = headers or {}
        body = None

        if files:
            # multipart/form-data
            boundary = "----FormBoundary" + str(random.randint(100000, 999999))
            hdrs["Content-Type"] = f"multipart/form-data; boundary={boundary}"

            parts = []
            for key, val in (data or {}).items():
                parts.append(f"--{boundary}".encode())
                parts.append(f'Content-Disposition: form-data; name="{key}"'.encode())
                parts.append(b"")
                parts.append(val.encode("utf-8") if isinstance(val, str) else val)

            for field_name, (filename, file_obj, mime_type) in (files or {}).items():
                parts.append(f"--{boundary}".encode())
                parts.append(f'Content-Disposition: form-data; name="{field_name}"; filename="{filename}"'.encode())
                parts.append(f"Content-Type: {mime_type}".encode())
                parts.append(b"")
                parts.append(file_obj.read())

            parts.append(f"--{boundary}--".encode())
            body = b"\r\n".join(parts)

        elif json_data:
            hdrs["Content-Type"] = "application/json"
            body = json.dumps(json_data).encode("utf-8")

        req = urllib.request.Request(url, data=body, headers=hdrs, method="POST")
        if "User-Agent" not in hdrs:
            req.add_header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")

        try:
            with urllib.request.urlopen(req, timeout=timeout) as resp:
                return resp.read().decode("utf-8"), resp.status
        except urllib.error.HTTPError as e:
            return e.read().decode("utf-8", errors="replace"), e.code


http = HttpClient()


# ============================================================
# 数据源 1: 微博热搜
# ============================================================
def fetch_weibo_hot():
    print_cyan("[1] 尝试抓取微博热搜...")
    headers = {
        "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36",
        "Referer": "https://weibo.com/",
        "Accept": "application/json, text/plain, */*",
        "Accept-Language": "zh-CN,zh;q=0.9",
        "Cookie": "SUB=_2AkMRgTfHf8NxqwJRmP4VyWvnaI10zQnEieKkDgQIJRMxHRl-yT9kqhUOtRB6OpPUxfeh1jPHx58qLgB4XDDEcBqFLXx1;",
    }

    try:
        body, status = http.get("https://weibo.com/ajax/side/hotSearch", headers=headers, timeout=15)
        data = json.loads(body)
        items = data.get("data", {}).get("realtime", [])
        if not items:
            # 尝试另一个接口
            print_yellow("  尝试备用微博接口...")
            body2, _ = http.get("https://weibo.com/ajax/statuses/hot_band", headers=headers, timeout=15)
            data2 = json.loads(body2)
            items = data2.get("data", {}).get("band_list", [])

        results = []
        for item in items[:FETCH_COUNT]:
            word = (item.get("word") or item.get("note") or "").strip()
            rank = item.get("rank", 0) or item.get("realpos", 0)
            category = item.get("category", "热搜")
            if word:
                content = f"# {word}\n\n"
                content += f"微博热搜第 {rank} 名\n"
                content += f"分类: {category}\n\n"
                content += f"本条目由爬虫自动抓取于 {time.strftime('%Y-%m-%d %H:%M:%S')}\n"
                results.append({
                    "title": word,
                    "content": content,
                    "category": "社交媒体",
                    "source": f"微博热搜 #{rank}"
                })

        if results:
            print_green(f"  [OK] 微博热搜抓取成功: {len(results)} 条")
        else:
            print_yellow(f"  [WARN] 微博返回空数据，可能需登录")
        return results

    except Exception as e:
        print_yellow(f"  [WARN] 微博热搜抓取失败: {e}")
        return []


# ============================================================
# 数据源 2: 百度热搜
# ============================================================
def fetch_baidu_hot():
    print_cyan("[2] 尝试抓取百度热搜...")
    headers = {
        "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36",
    }

    try:
        body, status = http.get("https://top.baidu.com/board?tab=realtime", headers=headers, timeout=15)
        results = []

        import re
        match = re.search(r'<!--s-data:(.*?)-->', body, re.DOTALL)
        if match:
            import html as html_mod
            raw = html_mod.unescape(match.group(1))
            data = json.loads(raw)
            cards = (data.get("data", {}).get("cards") or [])[:FETCH_COUNT]

            for i, card in enumerate(cards):
                content_list = card.get("content") or []
                for c in content_list:
                    word = c.get("word", "").strip()
                    desc = c.get("desc", "")
                    if word:
                        content = f"# {word}\n\n百度热搜第 {i+1} 名\n"
                        if desc:
                            content += f"简介: {desc}\n"
                        content += f"\n本条目由爬虫自动抓取于 {time.strftime('%Y-%m-%d %H:%M:%S')}\n"
                        results.append({
                            "title": word,
                            "content": content,
                            "category": "新闻资讯",
                            "source": f"百度热搜 #{i+1}"
                        })
                        break

        if results:
            print_green(f"  [OK] 百度热搜抓取成功: {len(results)} 条")
        else:
            print_yellow("  [WARN] 百度返回空数据")
        return results

    except Exception as e:
        print_yellow(f"  [WARN] 百度热搜抓取失败: {e}")
        return []


# ============================================================
# 数据源 3: 知乎热榜
# ============================================================
def fetch_zhihu_hot():
    print_cyan("[3] 尝试抓取知乎热榜...")
    headers = {
        "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36",
        "Referer": "https://www.zhihu.com/",
    }

    try:
        body, status = http.get(
            "https://www.zhihu.com/api/v3/feed/topstory/hot-lists/total?limit=50",
            headers=headers, timeout=15
        )
        data = json.loads(body)
        items = data.get("data", [])[:FETCH_COUNT]

        results = []
        for i, item in enumerate(items):
            target = item.get("target", {})
            title = target.get("title", "").strip()
            excerpt = target.get("excerpt", "")
            if title:
                content = f"# {title}\n\n知乎热榜第 {i+1} 名\n"
                if excerpt:
                    content += f"\n{excerpt}\n"
                content += f"\n本条目由爬虫自动抓取于 {time.strftime('%Y-%m-%d %H:%M:%S')}\n"
                results.append({
                    "title": title,
                    "content": content,
                    "category": "社交媒体",
                    "source": f"知乎热榜 #{i+1}"
                })

        if results:
            print_green(f"  [OK] 知乎热榜抓取成功: {len(results)} 条")
        else:
            print_yellow("  [WARN] 知乎返回空数据")
        return results

    except Exception as e:
        print_yellow(f"  [WARN] 知乎热榜抓取失败: {e}")
        return []


# ============================================================
# 备用数据
# ============================================================
def get_fallback_data():
    print_yellow("  所有网络来源抓取失败，使用内置热点数据")

    topics = [
        ("2026年AI行业年终盘点：大模型走向落地，Agent应用爆发", "社交媒体",
         "2026年是AI行业从「卷模型」走向「卷应用」的关键一年。各大厂商的大模型完成新一轮迭代，AI Agent在企业自动化领域大规模落地。据IDC报告，全球AI应用市场规模突破6000亿美元。"),
        ("苹果WWDC 2026前瞻：iOS 20或将迎来最大UI改版", "新闻资讯",
         "据多方消息透露，苹果将在WWDC 2026上发布iOS 20，这可能是自iOS 7以来最大规模的界面改版。全新设计语言代号「Glass」，主打空间感和动态光影效果。"),
        ("英伟达发布新一代GPU Blackwell Ultra，AI算力提升4倍", "技术文档",
         "英伟达今日正式发布Blackwell Ultra架构GPU，采用3nm制程，AI算力较上一代提升4倍。CEO黄仁勋称这是「为AGI时代准备的算力基础设施」。"),
        ("特斯拉Optimus机器人开始在工厂实际部署，超1000台", "新闻资讯",
         "特斯拉宣布Optimus人形机器人已在其德州超级工厂部署超过1000台，承担物料搬运和基础装配工作。马斯克称2027年将对外销售。"),
        ("全球首款量子计算机商用版发布，拥有1000+量子比特", "技术文档",
         "IBM联合谷歌发布全球首款商用量子计算机，拥有1000+量子比特。首批客户包括摩根大通和默克制药，用于金融建模和药物研发。"),
        ("2026年高考改革方案正式公布：新增AI素养科目", "新闻资讯",
         "教育部正式公布2026年高考改革方案，新增AI素养科目作为选考，语文作文引入AI辅助评分。方案将从2027年开始在试点省份实施。"),
        ("嫦娥八号成功着陆月球南极，开展水资源勘探任务", "新闻资讯",
         "嫦娥八号探测器成功着陆月球南极沙克尔顿环形山附近，将开展为期两年的水资源勘探和科学实验任务。这是中国探月工程四期的重要里程碑。"),
        ("《黑神话：悟空》DLC「大闹天宫」定档2026年8月20日", "社交媒体",
         "游戏科学宣布《黑神话：悟空》首个大型DLC「大闹天宫」将于2026年8月20日发布。新DLC包含36个新boss和全新战斗机制，全球玩家期待值拉满。"),
        ("全球首条600km/h磁悬浮商运线在成都正式开工", "新闻资讯",
         "全球首条时速600公里高速磁悬浮商业运营线在成都正式开工，线路全长280公里，连接成都和重庆。预计2029年通车，成渝通勤时间将缩短至30分钟。"),
        ("2026年诺贝尔文学奖揭晓：中国作家余华获奖", "新闻资讯",
         "瑞典文学院宣布2026年诺贝尔文学奖授予中国作家余华，表彰其「以冷静的笔触描绘普通人在时代洪流中的生存挣扎与尊严」。余华成为继莫言后第二位获此殊荣的中国作家。"),
        ("GPT-6或将于年底发布，参数规模突破百万亿", "技术文档",
         "OpenAI CEO Sam Altman在一档播客节目中暗示GPT-6可能在2026年底发布。据传参数规模将突破百万亿，并首次引入「世界模型」概念，具备更强的推理和规划能力。"),
        ("2026年双11电商大战提前启动，AI导购成新亮点", "社交媒体",
         "淘宝、京东、拼多多纷纷宣布2026年双11将于10月20日提前启动。今年各平台主打「AI导购」和「元宇宙逛街」概念，预计GMV将突破1.5万亿。"),
        ("COP31气候峰会达成历史性协议：2035年碳排放减少60%", "新闻资讯",
         "第31届联合国气候峰会在巴西闭幕，195个国家达成历史性协议，承诺2035年前全球碳排放减少60%。发达国家将每年提供5000亿美元气候资金。"),
        ("Python 4.0发布：性能提升300%", "技术文档",
         "Python软件基金会正式发布Python 4.0版本。新版本带来JIT编译器、更好的类型推断、原生异步支持，基准测试显示性能提升300%。但仍保持向后兼容Python 3.x。"),
        ("2026年全球人口突破83亿，印度正式超越中国", "新闻资讯",
         "联合国发布2026年世界人口报告，全球人口突破83亿。印度以14.7亿人口正式超越中国成为世界第一人口大国。非洲人口增速持续领跑全球。"),
        ("SpaceX星舰实现首次地球轨道往返，载人登火星进入倒计时", "新闻资讯",
         "SpaceX星舰SN30成功完成首次地球轨道往返飞行并安全着陆。马斯克宣布2028年执行首次载人火星任务，目前已有超过1000名志愿者报名。"),
        ("微软发布Windows 13：全面AI原生操作系统", "技术文档",
         "微软正式发布Windows 13，这是首个全面AI原生的操作系统。内置Copilot Pro可操控所有系统功能，AI助手可跨应用执行复杂任务，系统界面支持自然语言交互。"),
        ("2026年NBA总决赛：湖人4:3逆转凯尔特人夺冠", "社交媒体",
         "湖人队在1:3落后的绝境下连扳三场，以4:3逆转凯尔特人夺得2026年NBA总冠军。詹姆斯在G7砍下45分12篮板10助攻的三双数据，赛后泪洒赛场。"),
        ("日本宣布2030年实现全国自动驾驶普及", "新闻资讯",
         "日本政府宣布投资500亿美元加速自动驾驶基础设施建设，目标2030年实现全国干线公路L4级自动驾驶商业化运营。丰田、本田、日产成立自动驾驶联合体。"),
        ("全球首款脑机接口消费级产品发布，售价2999美元", "技术文档",
         "Neuralink发布全球首款消费级脑机接口设备「Link Pro」，售价2999美元。设备可让用户通过意念控制手机和电脑，首批10万台在24小时内售罄。"),
    ]

    results = []
    for i, (title, category, desc) in enumerate(topics):
        content = f"# {title}\n\n{desc}\n\n"
        content += f"本条目由爬虫自动生成于 {time.strftime('%Y-%m-%d %H:%M:%S')}\n"
        results.append({
            "title": title,
            "content": content,
            "category": category,
            "source": f"热点 #{i+1}"
        })
    return results


# ============================================================
# Framework 后端 API 调用
# ============================================================
class FrameworkAPI:
    def __init__(self, host, username, password):
        self.host = host
        self.token = None
        self.user_id = None
        self.username = username
        self.password = password

    def login(self):
        print_cyan("登录系统...")
        try:
            body, status = http.post(
                f"{self.host}/api/user/login",
                json_data={"username": self.username, "password": self.password},
                timeout=10
            )
            data = json.loads(body)
            if data.get("code") == 200:
                self.token = data["data"]["token"]
                self.user_id = data["data"]["userInfo"]["id"]
                print_green(f"  [OK] 登录成功 (userId={self.user_id})")
                return True
            else:
                print_red(f"  [FAIL] 登录失败: {data.get('message')}")
                return False
        except urllib.error.URLError as e:
            print_red(f"  [FAIL] 无法连接后端: {e.reason}")
            print_red(f"  请确认后端已启动: {self.host}")
            return False
        except Exception as e:
            print_red(f"  [FAIL] 错误: {e}")
            return False

    def upload_document(self, title, content, category):
        safe_title = title.replace("/", "_").replace("\\", "_")[:80]
        filename = safe_title + ".txt"

        # 写临时文件
        tmp_path = os.path.join(tempfile.gettempdir(), f"scraper_{random.randint(10000,99999)}.txt")
        with open(tmp_path, "w", encoding="utf-8") as f:
            f.write(content)

        try:
            with open(tmp_path, "rb") as f:
                body, status = http.post(
                    f"{self.host}/api/document/upload",
                    files={"file": (filename, f, "text/plain")},
                    data={
                        "title": title,
                        "category": category,
                        "authorId": str(self.user_id),
                        "authorName": "爬虫机器人",
                    },
                    headers={"Authorization": f"Bearer {self.token}"},
                    timeout=30
                )
            data = json.loads(body)
            if data.get("code") == 200:
                doc_id = data["data"]["id"]
                self._approve(doc_id)
                return doc_id
            return None
        except Exception as e:
            return None
        finally:
            try:
                os.remove(tmp_path)
            except:
                pass

    def _approve(self, doc_id):
        try:
            http.post(
                f"{self.host}/api/document/{doc_id}/approve",
                headers={"Authorization": f"Bearer {self.token}"},
                timeout=10
            )
        except:
            pass

    def add_views(self, doc_id, count=50):
        for _ in range(min(count, 50)):
            try:
                http.get(
                    f"{self.host}/api/document/{doc_id}",
                    headers={"Authorization": f"Bearer {self.token}"},
                    timeout=5
                )
            except:
                break


# ============================================================
# 主流程
# ============================================================
def main():
    print("=" * 60)
    print("   热搜爬虫 -> Framework 文档系统")
    print("   零依赖 · 纯 Python 标准库")
    print("=" * 60)
    print()

    # 1. 抓取
    all_items = []
    for fetcher in [fetch_weibo_hot, fetch_baidu_hot, fetch_zhihu_hot]:
        try:
            items = fetcher()
            if items:
                all_items.extend(items)
        except:
            pass
        if len(all_items) >= FETCH_COUNT:
            break
        time.sleep(1)

    if not all_items:
        all_items = get_fallback_data()

    print(f"\n  共获取 {len(all_items)} 条话题\n")

    # 2. 登录
    api = FrameworkAPI(BACKEND_HOST, ADMIN_USER, ADMIN_PASS)
    if not api.login():
        print_red("\n请确认:")
        print_red("  1. 后端已启动: http://localhost:8080")
        print_red("  2. admin 密码为 123456")
        return

    # 3. 上传
    print(f"\n开始上传...")
    print("-" * 40)
    success, failed = 0, 0
    doc_ids = []

    for i, item in enumerate(all_items):
        title = item["title"]
        doc_id = api.upload_document(title, item["content"], item["category"])
        if doc_id:
            success += 1
            doc_ids.append(doc_id)
            print(f"  [{i+1:2d}] + {title[:55]}")
        else:
            failed += 1
            print(f"  [{i+1:2d}] - {title[:55]} (失败)")
        time.sleep(0.15)

    # 4. 加浏览量
    if doc_ids:
        print(f"\n模拟浏览数据...")
        for doc_id in doc_ids[:15]:
            api.add_views(doc_id, random.randint(30, 200))
            time.sleep(0.05)
        print_green("  完成")

    # 5. 总结
    print("\n" + "=" * 60)
    print_green(f"  成功: {success} 篇  |  失败: {failed} 篇")
    print(f"  打开 http://localhost:3000/admin/dashboard 查看")
    print("=" * 60)


if __name__ == "__main__":
    try:
        main()
    except KeyboardInterrupt:
        print("\n\n已取消")
    except Exception as e:
        print_red(f"\n运行出错: {e}")
    input("\n按 Enter 退出...")
