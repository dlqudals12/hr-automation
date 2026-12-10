"""독립 실행 가능한 RAG 서비스의 최소 건강 상태 API.

임베딩, 벡터 검색, 외부 모델 호출은 아직 구현하지 않는다.
"""

from fastapi import FastAPI

app = FastAPI(title="HR RAG", docs_url=None, redoc_url=None)


@app.get("/health")
def health() -> dict[str, str]:
    """서비스 프로세스가 요청을 받을 수 있는지 확인한다."""
    return {"status": "ok"}
