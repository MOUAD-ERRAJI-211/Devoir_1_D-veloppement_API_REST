"""Gestion des erreurs : toutes les erreurs renvoient {"error": "CODE"}."""
import logging

from fastapi import FastAPI, Request
from fastapi.exceptions import RequestValidationError
from fastapi.responses import JSONResponse
from starlette.exceptions import HTTPException as StarletteHTTPException

log = logging.getLogger("registry")

PARAMS_NOT_VALID = "PARAMS_NOT_VALID"
BODY_NOT_VALID = "BODY_NOT_VALID"
RESOURCE_NOT_FOUND = "RESOURCE_NOT_FOUND"
PATH_NOT_FOUND = "PATH_NOT_FOUND"
SERVER_ERROR = "SERVER_ERROR"

STATUS = {
    PARAMS_NOT_VALID: 400,
    BODY_NOT_VALID: 400,
    RESOURCE_NOT_FOUND: 404,
    PATH_NOT_FOUND: 404,
    SERVER_ERROR: 500,
}


class ApiError(Exception):
    def __init__(self, code: str, detail=None):
        self.code = code
        self.detail = detail


def error_response(code: str, detail=None, status: int | None = None):
    body = {"error": code}
    if detail:
        body["detail"] = detail
    return JSONResponse(status_code=status or STATUS[code], content=body)


def register_handlers(app: FastAPI):

    @app.exception_handler(ApiError)
    async def api_error(_: Request, exc: ApiError):
        return error_response(exc.code, exc.detail)

    @app.exception_handler(RequestValidationError)
    async def validation_error(_: Request, exc: RequestValidationError):
        errors = exc.errors()
        # loc[0] vaut "body", "path" ou "query"
        in_body = any(e.get("loc", [None])[0] == "body" for e in errors)
        details = [
            {"field": ".".join(str(x) for x in e["loc"][1:]), "msg": e["msg"]}
            for e in errors
        ]
        return error_response(BODY_NOT_VALID if in_body else PARAMS_NOT_VALID, details)

    @app.exception_handler(StarletteHTTPException)
    async def http_error(_: Request, exc: StarletteHTTPException):
        if exc.status_code == 404:
            return error_response(PATH_NOT_FOUND)
        if exc.status_code == 405:
            # le chemin existe mais pas avec ce verbe
            return error_response(PATH_NOT_FOUND, "method not allowed", status=405)
        return JSONResponse(status_code=exc.status_code, content={"error": str(exc.detail)})

    @app.exception_handler(Exception)
    async def server_error(_: Request, exc: Exception):
        log.exception("erreur non geree: %s", exc)
        return error_response(SERVER_ERROR)
