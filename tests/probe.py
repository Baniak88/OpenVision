import subprocess,concurrent.futures,json,urllib.parse
def probe(pair):
    name,url=pair
    try:
        for _ in range(3):
            data=subprocess.check_output(['curl','-fsSL','--max-time','12','--max-filesize','10000000',url])
            if not data.startswith(b'#EXTM3U'):break
            links=[l for l in data.decode().splitlines() if l and not l.startswith('#')]
            url=urllib.parse.urljoin(url,links[-2] if b'#EXTINF' in data and len(links)>1 else links[0])
        result=subprocess.run(['ffprobe','-v','quiet','-protocol_whitelist','pipe','-show_entries','stream=codec_name,width,height','-of','json','-i','pipe:0'],input=data,capture_output=True,timeout=8)
        print(name,json.loads(result.stdout).get('streams',[]),flush=True)
    except Exception as err: print(name,str(err)[:40],flush=True)
lines=open('assets/list.m3u').read().splitlines()
with concurrent.futures.ThreadPoolExecutor(10) as pool:
    list(pool.map(probe,[(lines[i-1].split(',')[-1],line) for i,line in enumerate(lines) if line.startswith('https://')]))
