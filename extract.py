import fitz,re,json,pathlib
root=pathlib.Path(__file__).parent
stops=['Durham College Oshawa GO','Simcoe St S @ Athol St E','Dundas St @ Thickson Rd','Dundas St @ Brock St','Dundas St @ Hwy 412','Kingston Rd @ Harwood Ave','Kingston Rd @ Glenanna Rd','Kingston Rd @ Fairport Rd','Kingston Rd @ Sheppard Ave E','Scarborough Centre Bus Terminal','York Mills Bus Terminal','Yorkdale Bus Terminal']
east=stops[::-1]; east[3]='Kingston Rd @ Port Union Rd'; east[-2]='Centre St S @ Athol St W'
trips=[]
for p in fitz.open(root/'app/src/main/assets/Table92.pdf'):
 if p.number not in (2,3):continue
 words=p.get_text('words'); ids=[a for a in words if re.fullmatch(r'92\d{3}',a[4])]
 for a in sorted(ids,key=lambda a:(a[0]>500,a[1])):
  side=int(a[0]>500); row=sorted([b for b in words if abs(b[1]+b[3]-a[1]-a[3])<4 and (b[0]>500)==side]); route=next(b[4] for b in row if b[4] in ('92','92A')); names=(east if side else stops).copy(); start,step= {(2,0):(86.85,33.70),(2,1):(591.2,33.69),(3,0):(92.2,36.31),(3,1):(596.2,36.32)}[p.number,side]
  if p.number==3:names.remove('Dundas St @ Hwy 412')
  times={}; prev=-1; offset=0
  for i,name in enumerate(names):
   cell=[b[4] for b in row if abs(b[0]-start-step*i)<16 and re.fullmatch(r'\d{2}',b[4])];
   if not cell:continue
   assert len(cell)==2,(a,cell)
   h,m=map(int,cell); t=h*60+m
   if prev>=0 and t+offset<prev:
    if prev%1440>=22*60 and t<180:offset+=1440
    else: print('Source anomaly omitted',a[4],name,cell);continue
   prev=t+offset;times[name]=prev
  trips.append(dict(day='weekday' if p.number==2 else 'weekend',direction='east' if side else 'west',route=route,id=a[4],times=times))
print(len(trips),sum(len(t['times']) for t in trips)); (root/'app/src/main/assets/trips.json').write_text(json.dumps(trips,indent=2))
