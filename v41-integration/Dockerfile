FROM python:3.12-alpine
RUN apk upgrade --no-cache
WORKDIR /app
COPY adapter.py gateway.py container_gateway.py ./
COPY web ./web
ENV PYTHONDONTWRITEBYTECODE=1 PYTHONUNBUFFERED=1
USER 10001:10001
ENTRYPOINT ["python","/app/container_gateway.py"]
