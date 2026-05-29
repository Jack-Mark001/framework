# -*- coding: utf-8 -*-
"""自动发布讨论 — 零依赖，直接跑"""
import json, time, random, urllib.request, urllib.error

HOST = "http://localhost:8080"

class API:
    @staticmethod
    def post(url, data=None, headers=None, timeout=15):
        h = headers or {}
        h["Content-Type"] = "application/json"
        h.setdefault("User-Agent", "Mozilla/5.0")
        body = json.dumps(data).encode() if data else None
        req = urllib.request.Request(url, data=body, headers=h, method="POST")
        try:
            with urllib.request.urlopen(req, timeout=timeout) as r:
                return json.loads(r.read().decode())
        except urllib.error.HTTPError as e:
            return json.loads(e.read().decode())

    @staticmethod
    def get(url, headers=None, timeout=15):
        h = headers or {}
        h.setdefault("User-Agent", "Mozilla/5.0")
        req = urllib.request.Request(url, headers=h)
        with urllib.request.urlopen(req, timeout=timeout) as r:
            return json.loads(r.read().decode())

def login(user, pwd):
    r = API.post(f"{HOST}/api/user/login", {"username": user, "password": pwd})
    if r.get("code") == 200:
        return r["data"]["token"], r["data"]["userInfo"]
    raise Exception(f"登录失败: {r.get('message')}")

def create_topic(token, title, content="", doc_id=None, doc_name=None):
    body = {"title": title, "content": content or None}
    if doc_id:
        body["documentId"] = doc_id
        body["documentName"] = doc_name
    r = API.post(f"{HOST}/api/discussion/topic", body, {"Authorization": f"Bearer {token}"})
    if r.get("code") == 200:
        return r["data"]
    print(f"  创建失败: {r.get('message')}")
    return None

def add_comment(token, topic_id, content):
    r = API.post(f"{HOST}/api/discussion/comment", {
        "topicId": topic_id, "content": content, "parentId": 0
    }, {"Authorization": f"Bearer {token}"})
    return r.get("code") == 200

def get_documents(token):
    r = API.get(f"{HOST}/api/document/page?current=1&size=20&status=approved",
                {"Authorization": f"Bearer {token}"})
    return r.get("data", {}).get("records", [])

print("=" * 50)
print("  发布讨论")
print("=" * 50)

# 登录用户
print("\n登录 123...")
t1, u1 = login("123", "123456")
print(f"  OK: {u1['username']} (id={u1['id']})")

print("登录 12345...")
t2, u2 = login("12345", "123123")
print(f"  OK: {u2['username']} (id={u2['id']})")

# 获取文档列表
print("\n获取文档列表...")
docs = get_documents(t1)
print(f"  共 {len(docs)} 篇文档")
doc_map = {d.get("title",""): d for d in docs}

topics_created = []

# 用户123 发布的讨论（绑定文档）
print("\n--- 用户 123 发布讨论 ---")
ts = [
    ("这篇文章写得不错，但缺少具体数据支撑",
     "刚读完整体框架很好，但市场规模预测部分如果能引用IDC或Gartner的具体报告数据会更有说服力。建议增加AI伦理与监管的章节。",
     "2026年人工智能发展现状与趋势分析"),
    ("微服务架构中关于K8s的部分需要更新了",
     "K8s 1.30版本已经发布，里面的某些配置项已经deprecated。建议架构组更新一下容器编排部分。",
     "微服务架构最佳实践指南"),
    ("关于端午节放假——能否提前到18号下午就放？",
     "看了通知是19号开始放，但18号下午很多人已经心不在焉了😂 建议HR考虑灵活安排。",
     "2026年端午节放假通知"),
]

for title, content, doc_title in ts:
    doc = doc_map.get(doc_title)
    tid = create_topic(t1, title, content,
                       doc_id=doc["id"] if doc else None,
                       doc_name=doc_title if doc else None)
    if tid:
        topics_created.append((tid, t1))
        print(f"  + {title[:40]}... (id={tid})" + (f" → {doc_title[:20]}" if doc else ""))
    time.sleep(0.2)

# 用户12345 发布的讨论
print("\n--- 用户 12345 发布讨论 ---")
ts2 = [
    ("系统运维手册很实用，但缺了日志收集的方案",
     "写得很详细，建议补充ELK或者Loki的日志收集方案，目前只提到了Prometheus监控。",
     "系统运维手册 - 部署与监控篇"),
    ("数字化转型白皮书能不能出一个精简版？",
     "内容很好但太长了，我们给客户做方案的时候需要一个5页以内的精简版，方便快速翻阅。",
     "企业数字化转型白皮书(2026版)"),
    ("前端性能优化的虚拟列表方案实测效果如何？",
     "提到虚拟列表内存从800MB降到120MB，这个数据是在什么场景下测的？1000条数据的话800MB本身就不正常吧？",
     "前端性能优化实战经验总结"),
    ("Q2路线图里的AI文档摘要功能什么时候上线？",
     "等这个功能好久了，每天要手动写摘要太累了。能不能给个具体的上线时间？6月上旬还是中旬？",
     "Q2季度产品规划与迭代路线图"),
]

for title, content, doc_title in ts2:
    doc = doc_map.get(doc_title)
    tid = create_topic(t2, title, content,
                       doc_id=doc["id"] if doc else None,
                       doc_name=doc_title if doc else None)
    if tid:
        topics_created.append((tid, t2))
        print(f"  + {title[:40]}... (id={tid})" + (f" → {doc_title[:20]}" if doc else ""))
    time.sleep(0.2)

# 互相回复
print("\n--- 互相回复 ---")
replies = [
    (t2, "说的对，我也觉得AI伦理那部分很重要。最近欧盟AI Act全面实施了，建议作者补充相关合规内容。"),
    (t1, "K8s 1.30的changelog我看了，主要是增强了sidecar container的管理，对咱们影响不大。但确实该更新了。"),
    (t2, "日志方案可以考虑Loki + Grafana，比ELK轻量很多，适合我们这种中型项目。"),
    (t1, "精简版我来做吧，给我两周时间，提炼出核心框架和关键数据就行。"),
    (t2, "虚拟列表那个数据我也觉得奇怪，可能是包含了其他DOM节点或者没有及时GC。建议做profile分析。"),
    (t1, "我问了产品那边，AI摘要功能6月10号左右会上测试环境，中旬正式发布。再忍忍！"),
    (t2, "端午节那个提议太真实了😂，18号下午确实效率很低，支持提前放假！"),
]

for i, (token, content) in enumerate(replies):
    if i < len(topics_created):
        tid = topics_created[i][0]
        if add_comment(token, tid, content):
            print(f"  + 回复了话题 {tid}: {content[:30]}...")
    time.sleep(0.15)

print(f"\n完成！共发布 {len(topics_created)} 个讨论话题，{len(replies)} 条回复")
print("刷新讨论区页面查看: http://localhost:3000/user/discussion")
input("\n按 Enter 退出...")
