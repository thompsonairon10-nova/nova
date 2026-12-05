from __future__ import annotations
import json, urllib.error, urllib.request
from typing import Any, Callable
from chatti.protocol import ModelRequest, ModelResponse

HostModelFn = Callable[[ModelRequest], ModelResponse]

class DelegatedModelError(RuntimeError):
    pass

class HostModelGateway:
    def __init__(self) -> None:
        self._in_process_providers: dict[str, HostModelFn] = {}
        self._http_callbacks: dict[str, str] = {}
        self._active_host_app: str | None = None
        self._active_callback_url: str | None = None
        self._active_correlation_id: str = ""
        self.last_model_meta: dict[str, str] = {}

    def register_host_model(self, app_name: str, model_fn: HostModelFn | None = None, callback_url: str | None = None, set_active: bool = True) -> None:
        if model_fn is not None:
            self._in_process_providers[app_name] = model_fn
        if callback_url:
            self._http_callbacks[app_name] = callback_url
        if set_active or self._active_host_app is None:
            self._active_host_app = app_name
            if callback_url:
                self._active_callback_url = callback_url

    def bind_packet_context(self, source_app: str, correlation_id: str, context: dict[str, Any]) -> None:
        self._active_host_app = source_app
        self._active_correlation_id = correlation_id
        cb = context.get("model_callback_url")
        if cb:
            self._http_callbacks[source_app] = str(cb)
            self._active_callback_url = str(cb)
        else:
            self._active_callback_url = self._http_callbacks.get(source_app)

    def has_bound_model(self) -> bool:
        host = self._active_host_app
        return bool((host and host in self._in_process_providers) or self._active_callback_url or (host and host in self._http_callbacks))

    def complete(self, user_prompt: str, system_prompt: str = "", json_schema: dict[str, Any] | None = None, temperature: float = 0.2, max_tokens: int = 2048) -> ModelResponse:
        req = ModelRequest(correlation_id=self._active_correlation_id, system_prompt=system_prompt, user_prompt=user_prompt, json_schema=json_schema, temperature=temperature, max_tokens=max_tokens)
        host = self._active_host_app
        if host and host in self._in_process_providers:
            resp = self._in_process_providers[host](req)
            if resp.error:
                raise DelegatedModelError(resp.error)
            self.last_model_meta = {"provider": resp.provider, "model": resp.model}
            return resp
        cb_url = self._active_callback_url or (self._http_callbacks.get(host) if host else None)
        if cb_url:
            resp = self._post_model_http(cb_url, req)
            self.last_model_meta = {"provider": resp.provider, "model": resp.model}
            return resp
        raise DelegatedModelError(f"No host model bound for app '{host}'.")

    def _post_model_http(self, url: str, req: ModelRequest) -> ModelResponse:
        http_req = urllib.request.Request(url, data=json.dumps(req.to_dict()).encode("utf-8"), headers={"Content-Type": "application/json"}, method="POST")
        try:
            with urllib.request.urlopen(http_req, timeout=60) as raw_resp:
                parsed = ModelResponse.from_dict(json.loads(raw_resp.read().decode("utf-8")))
                if parsed.error:
                    raise DelegatedModelError(parsed.error)
                return parsed
        except (urllib.error.URLError, TimeoutError, json.JSONDecodeError, KeyError) as exc:
            raise DelegatedModelError(f"Host model callback failed: {exc}") from exc
