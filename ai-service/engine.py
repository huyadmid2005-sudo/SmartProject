import re, unicodedata
from datetime import date

def words(s):
    return set(re.findall(r'\w+', unicodedata.normalize('NFC', str(s)).lower()))
def num(v): return float(v or 0)
def analyze(d):
    p=d['project']; tasks=d['tasks']; people=d['people']; risks=d['risks']; mode=d['mode']; q=d.get('query',''); today=date.today().isoformat()
    open_tasks=[t for t in tasks if t['status']!='DONE']; overdue=[t for t in open_tasks if t.get('due_date') and str(t['due_date'])[:10]<today]; blocked=[t for t in open_tasks if t['status']=='BLOCKED']
    if mode in ('plan','breakdown'):
        phases=['Khảo sát và xác định yêu cầu','Thiết kế giải pháp','Triển khai','Kiểm tra và tích hợp','Nghiệm thu và bàn giao']
        return {'items':[{'title':s,'suggestion':f'{s}: {q or p["name"]}'} for s in phases], 'note':'Kế hoạch mẫu cần người quản lý hiệu chỉnh.'}
    if mode in ('assignment','estimate'):
        t=next((x for x in tasks if x['id']==d.get('taskId')),None)
        if not t: return {'note':'Hãy chọn công việc.'}
        if mode=='estimate':
            peers=[num(x['estimated_hours']) for x in tasks if x['id']!=t['id'] and x['task_type']==t['task_type']]
            return {'estimatedHours':round(sum(peers)/len(peers),1) if peers else None,'sampleSize':len(peers),'note':'Trung bình ước tính của công việc cùng loại; không phải dự báo thời gian thực tế.'}
        req=d.get('requirements',[]); results=[]
        for c in people:
            if t.get('team_id') and c.get('team_id')!=t['team_id']: continue
            skills={x['skill_id']:x for x in c.get('skills',[])}
            capacity=num(c['weekly_capacity'])*num(c['allocation_percent'])/100
            free=max(0,1-num(c['remaining_hours'])/capacity) if capacity else 0
            match=sum(min(1,num(skills.get(r['skill_id'],{}).get('proficiency'))/r['required_level']) for r in req)/len(req) if req else None
            exp=sum(min(1,num(skills.get(r['skill_id'],{}).get('experience_months'))/36) for r in req)/len(req) if req else None
            score=100*(.5*match+.3*free+.2*exp) if req else 100*free
            results.append({'name':c['full_name'],'score':round(score,1),'skillMatch':None if match is None else round(match*100,1),'availabilityProxy':round(free*100,1)})
        return {'items':sorted(results,key=lambda x:-x['score']),'note':'Giờ còn lại toàn dự án so với năng lực tuần chỉ là chỉ báo gần đúng; thiếu kỹ năng yêu cầu thì chỉ xếp hạng theo khả dụng.'}
    if mode=='delay': return {'overdue':len(overdue),'blocked':len(blocked),'items':[{'title':t['title'],'status':t['status'],'due':t.get('due_date')} for t in open_tasks if t in overdue or t in blocked],'note':'Cảnh báo theo hạn và trạng thái, không phải xác suất dự báo.'}
    if mode=='risk': return {'items':[{'title':r['title'],'score':r['score'],'action':'Ưu tiên giảm thiểu' if r['score']>=12 else 'Theo dõi'} for r in sorted(risks,key=lambda r:-r['score']) if r['status'] not in ('CLOSED','ACCEPTED')]}
    if mode=='meeting': return {'items':[{'title':s.strip()} for s in re.split(r'[\n;]+',q) if re.search(r'cần|phải|giao|hoàn thành|thực hiện|action|todo',s,re.I)],'note':'Trích câu chứa từ khóa; cần kiểm tra thủ công.'}
    if mode=='summary': return {'project':p['name'],'total':len(tasks),'done':len(tasks)-len(open_tasks),'overdue':len(overdue),'blocked':len(blocked),'openRisks':sum(r['status'] not in ('CLOSED','ACCEPTED') for r in risks)}
    if mode=='chat':
        w=words(q); ranked=sorted(tasks,key=lambda t:-len(w&words(t['title']+' '+str(t.get('description') or '')))); return {'items':[{'source':'Task #'+str(t['task_number']),'title':t['title'],'status':t['status'],'progress':t['progress']} for t in ranked[:5] if w&words(t['title']+' '+str(t.get('description') or ''))],'note':'Truy xuất từ công việc, chưa sử dụng LLM hoặc tài liệu.'}
    if mode=='workload': return {'items':[{'name':c['full_name'],'remainingHours':c['remaining_hours'],'weeklyAllocatedCapacity':round(num(c['weekly_capacity'])*num(c['allocation_percent'])/100,1)} for c in sorted(people,key=lambda c:-num(c['remaining_hours']))],'note':'So sánh tham khảo, chưa phân bổ công việc theo tuần.'}
    raise ValueError('Unknown mode')
