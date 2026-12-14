import unittest
from engine import analyze
class EngineTest(unittest.TestCase):
 def test_modes(self):
  d={'project':{'name':'Demo'},'tasks':[{'id':1,'task_number':1,'title':'API Java','description':'REST','status':'BLOCKED','task_type':'TASK','due_date':'2000-01-01','estimated_hours':8,'progress':10,'team_id':1},{'id':2,'task_number':2,'title':'API khác','status':'DONE','task_type':'TASK','estimated_hours':12,'progress':100}], 'people':[{'id':1,'full_name':'An','team_id':1,'weekly_capacity':40,'allocation_percent':100,'remaining_hours':8,'skills':[{'skill_id':1,'proficiency':5,'experience_months':36}]}], 'risks':[{'title':'Rủi ro','score':16,'status':'IDENTIFIED'}], 'requirements':[{'skill_id':1,'required_level':4}], 'taskId':1,'query':'Cần thực hiện API Java'}
  for mode in ('plan','breakdown','assignment','estimate','delay','risk','meeting','summary','chat','workload'):
   with self.subTest(mode=mode): self.assertTrue(analyze(dict(d,mode=mode)))
  self.assertEqual(analyze(dict(d,mode='assignment'))['items'][0]['score'],94)
  self.assertEqual(analyze(dict(d,mode='estimate'))['estimatedHours'],12)
  self.assertEqual(analyze(dict(d,mode='delay'))['overdue'],1)
if __name__=='__main__': unittest.main()
