import urllib.request, urllib.parse, urllib.error, http.cookiejar, time, re, sys, zipfile, io
if len(sys.argv)!=2 or not sys.argv[1].isdigit() or not 1 <= int(sys.argv[1]) <= 65535:
    raise SystemExit('Usage: python3 scripts/smoke-test.py PORT (fresh local demo only)')
base=f'http://127.0.0.1:{sys.argv[1]}/MobileShowroom/'
class NoRedirect(urllib.request.HTTPRedirectHandler):
    def redirect_request(self,*args,**kwargs): return None
opener=urllib.request.build_opener(urllib.request.ProxyHandler({}),urllib.request.HTTPCookieProcessor(http.cookiejar.CookieJar()),NoRedirect())
def req(path,data=None):
    encoded=urllib.parse.urlencode(data,doseq=True).encode() if data is not None else None
    try: res=opener.open(base+path,encoded,timeout=15)
    except urllib.error.HTTPError as e: res=e
    return res.code,res.headers,res.read()
def check(cond,label):
    assert cond,label
    print('PASS:',label,flush=True)
for _ in range(60):
    try:
        code,headers,body=req('login.jsp')
        if code==200: break
        print('waiting login:',code,flush=True)
    except OSError: pass
    time.sleep(.5)
else: raise RuntimeError('Tomcat login not available')
check(b'Local demo mode' in body,'Demo-mode banner present; no real database writes')
check(b'name="csrf"' in body,'Login page renders with CSRF token')
token=re.search(rb'name="csrf" value="([^"]+)"',body)[1].decode()
status,headers,_=req('report.jsp');check(status==302 and 'login.jsp' in headers['Location'],'Unauthenticated report access redirects')
status,_,_=req('LoginServlet',dict(username='admin',password='DemoOnly-2027!',csrf='invalid'));check(status==403,'Invalid CSRF rejected')
status,headers,body=req('LoginServlet',dict(username='admin',password='DemoOnly-2027!',csrf=token));check(status==302 and 'dashboard.jsp' in headers['Location'],'Admin login accepted')
for page in ['dashboard.jsp','addMobile.jsp','editMobile.jsp?id=3','billing.jsp','AccessoriesServlet','addAccessory.jsp','customers.jsp','report.jsp']:
    status,_,body=req(page);check(status==200,'Renders '+page)
    if page=='dashboard.jsp': token=re.search(rb'name="csrf" value="([^"]+)"',body)[1].decode()
status,headers,_=req('MobileServlet',dict(action='add',brand='DemoBrand',model='SmokeModel',price='1234.56',quantity='5',image_url='logo.png',csrf=token));check(status==302 and 'msg=Mobile+saved' in headers['Location'],'Add inventory mobile')
status,_,body=req('dashboard.jsp');check(b'SmokeModel' in body,'New mobile appears on dashboard')
status,_,body=req('AccessoryServlet?action=get_by_model&model=iPhone%2015');check(status==200 and b'20W USB-C Power Adapter' in body,'Compatible accessory API returns sample item')
status,headers,body=req('BillingServlet',dict(action='process',name='Demo Test',mobile='9999999999',email='buyer@example.com',address='Sample address',mobile_id='3',quantity='2',gst='18',accessoryIds=['1','1'],total_amount='1',csrf=token));check(status==302 and 'invoice.jsp?billId=' in headers['Location'],'Checkout succeeds with deliberately incorrect client total')
bill=re.search(r'billId=(\d+)',headers['Location'])[1]
status,_,body=req('invoice.jsp?billId='+bill);check(status==200 and b'Bill Generated Successfully' in body,'Invoice confirmation renders')
status,_,body=req('report.jsp');check(b'193048.00' in body and b'Demo Test' in body,'Server recalculates invoice total')
status,_,body=req('customers.jsp');check(b'Demo Test' in body,'Customer directory shows sale')
status,headers,body=req('BillingServlet?action=download&billId='+bill);check(status==200 and body.startswith(b'%PDF'),'PDF download is valid')
status,headers,body=req('ExportServlet');check(status==200 and zipfile.is_zipfile(io.BytesIO(body)),'Excel download is valid XLSX')
status,_,body=req('editSale?id='+bill);check(status==200 and b'Demo Test' in body,'Edit sale page opens')
status,headers,_=req('editSale',dict(id=bill,customerName='Demo Test',quantity='1',csrf=token));check(status==302 and 'success' in headers['Location'],'Revise quantity')
status,_,body=req('report.jsp');check(b'98766.00' in body,'Revised invoice total correct')
status,_,_=req('deleteSale?id='+bill);check(status==405,'GET cancellation forbidden')
status,headers,_=req('deleteSale',dict(id=bill,csrf=token));check(status==302 and 'success' in headers['Location'],'Cancellation executes')
status,_,body=req('report.jsp');check(b'CANCELLED' in body,'Cancellation retains invoice record')
status,_,body=req('dashboard.jsp');check(b'Stock: 25 units | Product ID: 3' in body,'Mobile stock restored')
status,_,body=req('AccessoryServlet?action=get_by_model&model=iPhone%2015');check(re.search(rb'"stock"\s*:\s*50',body) is not None,'Accessory stock restored')
status,_,_=req('invoice.jsp?billId=9999999999999999');check(status==400,'Malformed invoice ID rejected')
status,headers,_=req('LogoutServlet',dict(csrf=token));check(status==302 and 'login.jsp' in headers['Location'],'Logout')
status,headers,_=req('report.jsp');check(status==302 and 'login.jsp' in headers['Location'],'Protected page blocked following logout')
print('ALL SMOKE CHECKS PASSED')
