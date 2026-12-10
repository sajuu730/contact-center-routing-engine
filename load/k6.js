import http from 'k6/http';
import {check} from 'k6';
export const options={vus:10,duration:'30s',thresholds:{http_req_failed:['rate<0.01'],http_req_duration:['p(95)<500']}};
export default function(){const r=http.post((__ENV.BASE_URL||'http://localhost:8080')+'/tasks',JSON.stringify({channel:'CHAT',skill:'sales',priority:5,slaSeconds:60}),{headers:{'Content-Type':'application/json','Idempotency-Key':__ENV.RUN_ID+'-'+__VU+'-'+__ITER}});check(r,{'created':r=>r.status===200});}
